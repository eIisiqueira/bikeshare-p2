package br.ufal.ic.p2.bikeshare.modelo.usuario;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.NomeNuloException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoSemMensalidadeException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.IdUsuarioNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.SenhaCurtaException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.SenhaNulaException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioComAluguelEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoPessoaFisicaException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoPessoaJuridicaException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.MetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.SaldoPreCarregado;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.SemMetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.TipoMetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.penalidade.Penalidade;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Usuário do BIKESHARE. Concentra tudo o que pessoa física e jurídica têm em comum
 * (dados de acesso, plano, pagamento, estado, aluguel ativo, pendências e histórico).
 * <p>
 * O que muda entre os subtipos é só o documento: CPF ({@link UsuarioPessoaFisica}) ou
 * CNPJ + razão social ({@link UsuarioPessoaJuridica}). A base responde "não se aplica"
 * para esses atributos e cada subclasse sobrescreve o seu.
 * <p>
 * O usuário nunca fica com dados inválidos: construtor e métodos de alteração validam tudo.
 */
public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 2L;
    private static final String FORMATO_EMAIL = "[^@\\s]+@[^@\\s]+";
    private static final int TAMANHO_MINIMO_SENHA = 2;

    private final String id;
    private String nome;
    private String email;
    private String senha;
    private Plano plano;
    /** Mensalidade contratada; {@code null} se o plano não tem mensalidade. */
    private BigDecimal mensalidade;
    private MetodoPagamento metodoPagamento = new SemMetodoPagamento();
    /**
     * Saldo pré-carregado do usuário. Fica guardado mesmo quando ele troca para outro método,
     * para não perder o saldo (US3); volta a ser o método de pagamento se ele o escolher de novo.
     */
    private final SaldoPreCarregado saldoPreCarregado = new SaldoPreCarregado();
    private EstadoUsuario estado = EstadoUsuario.ATIVO;
    /** Penalidades não quitadas; enquanto houver alguma, o usuário fica inadimplente. */
    private final ArrayList<Penalidade> penalidades = new ArrayList<>();
    private Aluguel aluguelAtivo;
    private final ArrayList<Aluguel> historico = new ArrayList<>();

    /**
     * Valida, nesta ordem: nome, email (vazio e formato), senha (vazia) e plano/mensalidade.
     * O documento é validado em seguida pela subclasse.
     */
    protected Usuario(String id, String nome, String email, String senha, Plano plano, BigDecimal mensalidade)
            throws BikeshareException {
        this.id = Validador.obrigatorio(id, IdUsuarioNuloException::new);
        alterarNome(nome);
        alterarEmail(email);
        alterarSenha(senha);
        this.plano = Validador.presente(plano, PlanoInvalidoException::new);
        plano.validarMensalidadeContratada(mensalidade);
        this.mensalidade = mensalidade;
    }

    /** Token do tipo: {@code pessoaFisica} ou {@code pessoaJuridica}. */
    public abstract String getTipo();

    /** @throws UsuarioNaoPessoaFisicaException se o usuário não for pessoa física */
    public String getCpf() throws BikeshareException {
        throw new UsuarioNaoPessoaFisicaException();
    }

    /** @throws UsuarioNaoPessoaJuridicaException se o usuário não for pessoa jurídica */
    public String getCnpj() throws BikeshareException {
        throw new UsuarioNaoPessoaJuridicaException();
    }

    /** @throws UsuarioNaoPessoaJuridicaException se o usuário não for pessoa jurídica */
    public String getRazaoSocial() throws BikeshareException {
        throw new UsuarioNaoPessoaJuridicaException();
    }

    /** @throws PlanoSemMensalidadeException se o plano do usuário não cobra mensalidade */
    public BigDecimal getMensalidade() throws PlanoSemMensalidadeException {
        return Validador.presente(mensalidade, PlanoSemMensalidadeException::new);
    }

    /** Corrida em andamento, se houver. */
    public Optional<Aluguel> getAluguelAtivo() {
        return Optional.ofNullable(aluguelAtivo);
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public EstadoUsuario getEstado() { return estado; }
    public MetodoPagamento getMetodoPagamento() { return metodoPagamento; }

    // ---------------------------------------------------------------- alterações (sempre validadas)

    public final void alterarNome(String novoNome) throws NomeNuloException {
        this.nome = Validador.obrigatorio(novoNome, NomeNuloException::new);
    }

    public final void alterarEmail(String novoEmail) throws BikeshareException {
        Validador.obrigatorio(novoEmail, EmailNuloException::new);
        this.email = Validador.formato(novoEmail, FORMATO_EMAIL, EmailInvalidoException::new);
    }

    /**
     * A senha não pode ser vazia nem ter menos de {@value #TAMANHO_MINIMO_SENHA} caracteres.
     * O mínimo é 2 porque os testes aceitam senhas curtas como "x9" (US3).
     */
    public final void alterarSenha(String novaSenha) throws BikeshareException {
        Validador.obrigatorio(novaSenha, SenhaNulaException::new);
        if (novaSenha.length() < TAMANHO_MINIMO_SENHA) {
            throw new SenhaCurtaException(TAMANHO_MINIMO_SENHA);
        }
        this.senha = novaSenha;
    }

    /**
     * Troca de plano. Escolher o plano atual não muda nada (preserva a mensalidade contratada);
     * outro plano entra com a mensalidade padrão dele.
     */
    public void alterarPlano(Plano novo) throws PlanoInvalidoException {
        Validador.presente(novo, PlanoInvalidoException::new);
        if (novo == plano) {
            return;
        }
        plano = novo;
        mensalidade = novo.getMensalidadePadrao().orElse(null);
    }

    /**
     * Troca o método de pagamento pelo indicado no comando. Ao voltar para saldo pré-carregado,
     * o usuário reencontra o saldo que já tinha.
     *
     * @param dados dados extras do método (cartão: número e validade; pix: chave; saldo: nenhum)
     * @throws BikeshareException método inexistente, quantidade errada de dados ou dados inválidos
     */
    public void escolherMetodoPagamento(String metodo, String... dados) throws BikeshareException {
        this.metodoPagamento = TipoMetodoPagamento.criar(metodo, saldoPreCarregado, dados);
    }

    /** Recarrega o saldo; só funciona se o método atual for saldo pré-carregado. */
    public void recarregarSaldo(String valor) throws BikeshareException {
        metodoPagamento.recarregar(valor);
    }

    public boolean usaEmail(String outroEmail) {
        return outroEmail != null && email.equalsIgnoreCase(outroEmail.trim());
    }

    // ---------------------------------------------------------------- aluguel e cobrança

    /**
     * Regras do usuário para iniciar uma corrida: não pode estar inadimplente, nem ter outra
     * em andamento, e o método de pagamento precisa permitir a retirada.
     */
    public void validarInicioDeAluguel() throws BikeshareException {
        estado.validarNovoAluguel();
        if (temAluguelEmAndamento()) {
            throw new UsuarioComAluguelEmAndamentoException();
        }
    }

    /** Verifica se o método de pagamento atual permite iniciar uma corrida. */
    public void validarPagamentoParaRetirada() throws BikeshareException {
        metodoPagamento.validarRetirada();
    }

    public boolean temAluguelEmAndamento() {
        return aluguelAtivo != null;
    }

    public void iniciarAluguel(Aluguel aluguel) throws BikeshareException {
        validarInicioDeAluguel();
        aluguelAtivo = aluguel;
        historico.add(aluguel);
    }

    /** Encerra o aluguel ativo; só o próprio aluguel em andamento pode ser encerrado. */
    public void encerrarAluguel(Aluguel aluguel) throws AluguelNaoEmAndamentoException {
        if (aluguel == null || aluguel != aluguelAtivo) {
            throw new AluguelNaoEmAndamentoException();
        }
        aluguelAtivo = null;
    }

    public void cobrar(BigDecimal valor) throws BikeshareException {
        metodoPagamento.cobrar(valor);
    }

    /**
     * Registra uma penalidade não quitada (de qualquer tipo) e torna o usuário inadimplente.
     * Só novas retiradas ficam bloqueadas: uma corrida em andamento ainda pode ser devolvida.
     */
    public void receberPenalidade(Penalidade penalidade) {
        penalidades.add(penalidade);
        estado = EstadoUsuario.INADIMPLENTE;
    }

    /** Soma das penalidades não quitadas. */
    public BigDecimal getPendencias() {
        return penalidades.stream().map(Penalidade::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public Plano getPlano() { return plano; }

    /** Quantas corridas o usuário já iniciou, em qualquer estado (inclusive canceladas e expiradas). */
    public int getQuantidadeDeAlugueis() {
        return historico.size();
    }

    /** Soma do que foi pago em todas as corridas; canceladas, expiradas e em andamento contam zero. */
    public BigDecimal getTotalGasto() {
        return historico.stream().map(Aluguel::getValorPago).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
