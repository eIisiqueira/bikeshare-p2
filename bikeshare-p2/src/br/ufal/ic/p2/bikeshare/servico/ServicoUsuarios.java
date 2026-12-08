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
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaFisica;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaJuridica;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

import java.math.BigDecimal;

/**
 * Casos de uso de usuário (US1 a US4): cadastro, consulta, alteração e remoção.
 * <p>
 * Aqui fica só o que depende do cadastro inteiro (email único, busca de plano, geração de id);
 * a validação dos dados de cada usuário é feita pelo próprio {@link Usuario}. Toda alteração
 * passa pelo {@link ExecutorDeComandos}, que desfaz o comando se ele falhar.
 */
public class ServicoUsuarios {
    private final EstadoSistema estado;
    private final ExecutorDeComandos executor;

    /** Como montar o usuário do tipo certo depois que id, plano e mensalidade já foram resolvidos. */
    @FunctionalInterface
    private interface NovoUsuario {
        Usuario criar(String id, Plano plano, BigDecimal mensalidade) throws BikeshareException;
    }

    public ServicoUsuarios(EstadoSistema estado, ExecutorDeComandos executor) {
        this.estado = estado;
        this.executor = executor;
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
            Usuario usuario = novoUsuario.criar(estado.novoIdUsuario(), plano, valorMensal);
            estado.adicionar(usuario);
            return usuario.getId();
        });
    }

    private static void validarTipo(String tipoInformado, String tipoEsperado) throws TipoInvalidoException {
        if (!tipoEsperado.equals(tipoInformado)) {
            throw new TipoInvalidoException();
        }
    }

    private Plano planoInformado(String nomePlano) throws BikeshareException {
        return estado.buscarPlano(nomePlano == null ? EstadoSistema.PLANO_AVULSO : nomePlano);
    }

    private static BigDecimal mensalidadeInformada(Plano plano, String nomePlano, String mensalidade)
            throws BikeshareException {
        return nomePlano == null ? null : plano.lerMensalidadeContratada(mensalidade);
    }

    /** Recusa um email já usado por outro usuário (sem diferenciar maiúsculas de minúsculas). */
    private void validarEmailLivre(String email, Usuario dono) throws EmailJaCadastradoException {
        Usuario atual = estado.procurarUsuarioPorEmail(email);
        if (atual != null && atual != dono) {
            throw new EmailJaCadastradoException();
        }
    }

    public String getAtributo(String idUsuario, String atributo) throws BikeshareException {
        return estado.buscarUsuario(idUsuario).getAtributo(atributo);
    }

    public String getPorEmail(String email) throws BikeshareException {
        Validador.obrigatorio(email, EmailNuloException::new);
        Usuario usuario = estado.procurarUsuarioPorEmail(email);
        return Validador.presente(usuario, UsuarioNaoExisteException::new).getId();
    }

    /** Altera nome, email, senha ou plano, recarrega saldo, ou escolhe saldo pré-carregado. */
    public void alterar(String idUsuario, String atributo, String valor) throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = estado.buscarUsuario(idUsuario);
            switch (atributo) {
                case "nome" -> usuario.alterarNome(valor);
                case "email" -> alterarEmail(usuario, valor);
                case "senha" -> usuario.alterarSenha(valor);
                case "plano" -> usuario.alterarPlano(estado.buscarPlano(valor));
                case "saldo" -> usuario.recarregarSaldo(valor);
                case "metodoPagamento" -> usuario.escolherMetodoPagamento(valor);
                default -> throw new AtributoNaoAlteravelException();
            }
        });
    }

    private void alterarEmail(Usuario usuario, String email) throws BikeshareException {
        validarEmailLivre(email, usuario);
        usuario.alterarEmail(email);
    }

    /** Altera o método de pagamento com dados extras (pix: chave; cartão: número e validade). */
    public void alterarMetodoPagamento(String idUsuario, String atributo, String metodo, String... dados)
            throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = estado.buscarUsuario(idUsuario);
            if (!"metodoPagamento".equals(atributo)) {
                throw new AtributoNaoAlteravelException();
            }
            usuario.escolherMetodoPagamento(metodo, dados);
        });
    }

    /** Remove o usuário, desde que ele não tenha aluguel em andamento. */
    public void remover(String idUsuario) throws BikeshareException {
        executor.executar(() -> {
            Usuario usuario = estado.buscarUsuario(idUsuario);
            if (usuario.temAluguelEmAndamento()) {
                throw new RemocaoUsuarioComAluguelException();
            }
            estado.remover(usuario);
        });
    }
}
