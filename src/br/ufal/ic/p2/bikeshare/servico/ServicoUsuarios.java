package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoAlteravelException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.TipoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailJaCadastradoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.RemocaoUsuarioComAluguelException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;
import br.ufal.ic.p2.bikeshare.modelo.penalidade.TipoPenalidade;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaFisica;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaJuridica;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioPlanos;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioUsuarios;
import br.ufal.ic.p2.bikeshare.servico.atributo.AtributosHistorico;
import br.ufal.ic.p2.bikeshare.servico.atributo.AtributosUsuario;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * Casos de uso de usuário (US1 a US4): cadastro, consulta, alteração e remoção.
 * <p>
 * Aqui fica só o que depende do cadastro inteiro (email único, busca de plano, geração de id);
 * a validação dos dados de cada usuário é feita pelo próprio {@link Usuario}. Toda alteração
 * passa pelo {@link ExecutorDeComandos}, que desfaz o comando se ele falhar.
 */
public class ServicoUsuarios {
    private final RepositorioUsuarios usuarios;
    private final RepositorioPlanos planos;
    private final ExecutorDeComandos executor;
    /** Atributos alteráveis por {@code alterarUsuario} com um único valor, e como alterar cada um. */
    private final Map<String, Alteracao> alteracoes;

    /** Alteração de um atributo do usuário a partir do valor em texto do comando. */
    @FunctionalInterface
    private interface Alteracao {
        void aplicar(Usuario usuario, String valor) throws BikeshareException;
    }

    /** Como montar o usuário do tipo certo depois que id, plano e mensalidade já foram resolvidos. */
    @FunctionalInterface
    private interface NovoUsuario {
        Usuario criar(String id, Plano plano, BigDecimal mensalidade) throws BikeshareException;
    }

    public ServicoUsuarios(EstadoSistema estado, ExecutorDeComandos executor) {
        this.usuarios = estado.getUsuarios();
        this.planos = estado.getPlanos();
        this.executor = executor;
        this.alteracoes = Map.of(
                "nome", Usuario::alterarNome,
                "email", this::alterarEmail,
                "senha", Usuario::alterarSenha,
                "plano", this::alterarPlano,
                "saldo", Usuario::recarregarSaldo,
                "metodoPagamento", Usuario::escolherMetodoPagamento);
    }

    /** Cadastra um usuário pessoa física; {@code nomePlano == null} quando o comando não informa plano. */
    public String criarPessoaFisica(String nome, String email, String senha, String tipo, String cpf,
                                    String nomePlano, String mensalidade) throws BikeshareException {
        return cadastrar(email, tipo, UsuarioPessoaFisica.TIPO, nomePlano, mensalidade,
                (id, plano, valorMensal) -> new UsuarioPessoaFisica(id, nome, email, senha, plano, valorMensal, cpf));
    }

    /** Cadastra um usuário pessoa jurídica. Mesmas regras da pessoa física, com CNPJ e razão social. */
    public String criarPessoaJuridica(String nome, String email, String senha, String tipo, String cnpj,
                                      String razaoSocial, String nomePlano, String mensalidade)
            throws BikeshareException {
        return cadastrar(email, tipo, UsuarioPessoaJuridica.TIPO, nomePlano, mensalidade,
                (id, plano, valorMensal) -> new UsuarioPessoaJuridica(id, nome, email, senha, plano, valorMensal,
                        cnpj, razaoSocial));
    }

    /** Sequência comum aos dois tipos: email livre → tipo → plano → mensalidade → criação → registro. */
    private String cadastrar(String email, String tipoInformado, String tipoEsperado, String nomePlano,
                             String mensalidade, NovoUsuario novoUsuario) throws BikeshareException {
        return executor.executar(() -> {
            validarEmailLivre(email, null);
            validarTipo(tipoInformado, tipoEsperado);
            Plano plano = planoInformado(nomePlano);
            BigDecimal valorMensal = mensalidadeInformada(plano, nomePlano, mensalidade);
            Usuario usuario = novoUsuario.criar(usuarios.novoId(), plano, valorMensal);
            usuarios.adicionar(usuario);
            return usuario.getId();
        });
    }

    private static void validarTipo(String tipoInformado, String tipoEsperado) throws TipoInvalidoException {
        if (!tipoEsperado.equals(tipoInformado)) {
            throw new TipoInvalidoException();
        }
    }

    private Plano planoInformado(String nomePlano) throws BikeshareException {
        return planos.buscar(nomePlano == null ? RepositorioPlanos.AVULSO : nomePlano);
    }

    private static BigDecimal mensalidadeInformada(Plano plano, String nomePlano, String mensalidade)
            throws BikeshareException {
        return nomePlano == null ? null : plano.lerMensalidadeContratada(mensalidade).orElse(null);
    }

    /** Recusa um email já usado por outro usuário (sem diferenciar maiúsculas de minúsculas). */
    private void validarEmailLivre(String email, Usuario dono) throws EmailJaCadastradoException {
        Optional<Usuario> atual = usuarios.procurarPorEmail(email);
        if (atual.isPresent() && atual.get() != dono) {
            throw new EmailJaCadastradoException();
        }
    }

    public String getAtributo(String idUsuario, String atributo) throws BikeshareException {
        return AtributosUsuario.ler(usuarios.buscar(idUsuario), atributo);
    }

    /**
     * Lança uma penalidade de dano ou de uso indevido (US13); o usuário fica inadimplente.
     * Ordem dos erros: usuário, tipo, valor e motivo.
     */
    public void lancarPenalidade(String idUsuario, String tipo, String valor, String motivo)
            throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = usuarios.buscar(idUsuario);
            TipoPenalidade tipoPenalidade = TipoPenalidade.de(tipo);
            usuario.receberPenalidade(tipoPenalidade.criar(Validador.valorEmDinheiro(valor), motivo));
        });
    }

    /** Quantidade de corridas do usuário (o resumo padrão do histórico). */
    public String getHistoricoAlugueis(String idUsuario) throws BikeshareException {
        return getHistoricoAlugueis(idUsuario, AtributosHistorico.PADRAO);
    }

    /** Resumo do histórico de aluguéis do usuário: quantidade de corridas ou total gasto. */
    public String getHistoricoAlugueis(String idUsuario, String atributo) throws BikeshareException {
        return AtributosHistorico.ler(usuarios.buscar(idUsuario), atributo);
    }

    public String getPorEmail(String email) throws BikeshareException {
        Validador.obrigatorio(email, EmailNuloException::new);
        return usuarios.procurarPorEmail(email).orElseThrow(UsuarioNaoExisteException::new).getId();
    }

    /** Altera nome, email, senha ou plano, recarrega saldo, ou escolhe saldo pré-carregado. */
    public void alterar(String idUsuario, String atributo, String valor) throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = usuarios.buscar(idUsuario);
            Alteracao alteracao = atributo == null ? null : alteracoes.get(atributo);
            Validador.presente(alteracao, AtributoNaoAlteravelException::new).aplicar(usuario, valor);
        });
    }

    private void alterarEmail(Usuario usuario, String email) throws BikeshareException {
        validarEmailLivre(email, usuario);
        usuario.alterarEmail(email);
    }

    private void alterarPlano(Usuario usuario, String nomePlano) throws BikeshareException {
        usuario.alterarPlano(planos.buscar(nomePlano));
    }

    /** Altera o método de pagamento com dados extras (pix: chave; cartão: número e validade). */
    public void alterarMetodoPagamento(String idUsuario, String atributo, String metodo, String... dados)
            throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = usuarios.buscar(idUsuario);
            if (!"metodoPagamento".equals(atributo)) {
                throw new AtributoNaoAlteravelException();
            }
            usuario.escolherMetodoPagamento(metodo, dados);
        });
    }

    /** Remove o usuário, desde que ele não tenha aluguel em andamento. */
    public void remover(String idUsuario) throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = usuarios.buscar(idUsuario);
            if (usuario.temAluguelEmAndamento()) {
                throw new RemocaoUsuarioComAluguelException();
            }
            usuarios.remover(usuario);
        });
    }
}
