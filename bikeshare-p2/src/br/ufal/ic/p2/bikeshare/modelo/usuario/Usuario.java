package br.ufal.ic.p2.bikeshare.modelo.usuario;

import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.NomeNuloException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNaoPositivoException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoSemMensalidadeException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.IdUsuarioNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.SenhaNulaException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioComAluguelEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioInadimplenteException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoPessoaFisicaException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoPessoaJuridicaException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.MetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.SaldoPreCarregado;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.SemMetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.TipoMetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
    private static final long serialVersionUID = 1L;
    private static final String FORMATO_EMAIL = "[^@\\s]+@[^@\\s]+";

    private final String id;
    private String nome;
    private String email;
    private String senha;
    private Plano plano;
    /** Mensalidade contratada; {@code null} se o plano não tem mensalidade. */
    private BigDecimal mensalidade;
    private MetodoPagamento metodoPagamento = new SemMetodoPagamento();
    /** Carteira guardada mesmo quando o usuário troca para outro método, para não perder o saldo. */
    private final SaldoPreCarregado carteira = new SaldoPreCarregado();
    private EstadoUsuario estado = EstadoUsuario.ATIVO;
    private BigDecimal pendencias = BigDecimal.ZERO;
    private Aluguel aluguelAtivo;
    private final List<Aluguel> historico = new ArrayList<>();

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

    protected String getCpf() throws BikeshareException {
        throw new UsuarioNaoPessoaFisicaException();
    }

    protected String getCnpj() throws BikeshareException {
        throw new UsuarioNaoPessoaJuridicaException();
    }

    protected String getRazaoSocial() throws BikeshareException {
        throw new UsuarioNaoPessoaJuridicaException();
    }

    /**
     * Devolve um atributo já formatado como os testes esperam. Atributos do documento e do
     * método de pagamento são respondidos pelos objetos responsáveis por eles.
     *
     * @throws BikeshareException se o atributo não existe ou não se aplica a este usuário
     */
    public String getAtributo(String atributo) throws BikeshareException {
        return switch (atributo) {
            case "nome" -> nome;
            case "email" -> email;
            case "senha" -> senha;
            case "tipo" -> getTipo();
            case "estado" -> estado.toString();
            case "plano" -> plano.getNome();
            case "mensalidade" -> Formatador.dinheiro(getMensalidade());
            case "aluguelAtivo" -> aluguelAtivo == null ? "nenhum" : aluguelAtivo.getId();
            case "totalPendencias" -> Formatador.dinheiro(pendencias);
            default -> getAtributoDocumento(atributo);
        };
    }

    private String getAtributoDocumento(String atributo) throws BikeshareException {
        return switch (atributo) {
            case "cpf" -> getCpf();
            case "cnpj" -> getCnpj();
            case "razaoSocial" -> getRazaoSocial();
            default -> metodoPagamento.getAtributo(atributo);
        };
    }

    private BigDecimal getMensalidade() throws PlanoSemMensalidadeException {
        return Validador.presente(mensalidade, PlanoSemMensalidadeException::new);
    }

    // ---------------------------------------------------------------- alterações (sempre validadas)

    public final void alterarNome(String novoNome) throws NomeNuloException {
        this.nome = Validador.obrigatorio(novoNome, NomeNuloException::new);
    }

    public final void alterarEmail(String novoEmail) throws BikeshareException {
        Validador.obrigatorio(novoEmail, EmailNuloException::new);
        Validador.formato(novoEmail, FORMATO_EMAIL, EmailInvalidoException::new);
        this.email = novoEmail;
    }

    /** A senha só precisa não ser vazia: os testes aceitam senhas curtas (ex.: "x9" na US3). */
    public final void alterarSenha(String novaSenha) throws SenhaNulaException {
        this.senha = Validador.obrigatorio(novaSenha, SenhaNulaException::new);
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
        mensalidade = novo.getMensalidadePadrao();
    }

    /**
     * Troca o método de pagamento pelo indicado no comando. Ao voltar para saldo pré-carregado,
     * o usuário reencontra o saldo que já tinha.
     *
     * @param dados dados extras do método (cartão: número e validade; pix: chave; saldo: nenhum)
     * @throws BikeshareException método inexistente, quantidade errada de dados ou dados inválidos
     */
    public void escolherMetodoPagamento(String metodo, String... dados) throws BikeshareException {
        this.metodoPagamento = TipoMetodoPagamento.criar(metodo, carteira, dados);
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
        if (estado == EstadoUsuario.INADIMPLENTE) {
            throw new UsuarioInadimplenteException();
        }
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

    /** Lança uma penalidade não quitada: soma às pendências e torna o usuário inadimplente. */
    public void aplicarPenalidade(BigDecimal valor) throws ValorNaoPositivoException {
        if (valor == null || valor.signum() <= 0) {
            throw new ValorNaoPositivoException();
        }
        pendencias = pendencias.add(valor);
        estado = EstadoUsuario.INADIMPLENTE;
    }

    public String getId() { return id; }
    public Plano getPlano() { return plano; }

    /** Cópia somente leitura do histórico: quem chama não consegue alterá-lo. */
    public List<Aluguel> getHistorico() {
        return List.copyOf(historico);
    }
}
