package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoAlteravelException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.TipoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailJaCadastradoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.EmailNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.RemocaoUsuarioComAluguelException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.modelo.pagamento.TipoMetodoPagamento;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaFisica;
import br.ufal.ic.p2.bikeshare.modelo.usuario.UsuarioPessoaJuridica;
import br.ufal.ic.p2.bikeshare.sistema.EstadoSistema;

import java.math.BigDecimal;

/**
 * Casos de uso de usuário (US1 a US4): cadastro, consulta, alteração e remoção.
 * <p>
 * Aqui fica só o que depende do cadastro inteiro (email único, busca de plano, geração de id);
 * a validação dos dados de cada usuário é feita pelo próprio {@link Usuario}.
 */
public class ServicoUsuarios {
    private final EstadoSistema estado;

    public ServicoUsuarios(EstadoSistema estado) {
        this.estado = estado;
    }

    /** Cadastra um usuário pessoa física; {@code plano == null} quando o comando não informa plano. */
    public String criarPessoaFisica(String nome, String email, String senha, String tipo, String cpf,
                                    String plano, String mensalidade) throws BikeshareException {
        validarCadastro(email, tipo, UsuarioPessoaFisica.TIPO);
        Plano p = planoInformado(plano);
        BigDecimal m = mensalidadeInformada(p, plano, mensalidade);
        return registrar(new UsuarioPessoaFisica(estado.novoIdUsuario(), nome, email, senha, p, m, cpf));
    }

    /** Cadastra um usuário pessoa jurídica. Mesmas regras da pessoa física, com CNPJ e razão social. */
    public String criarPessoaJuridica(String nome, String email, String senha, String tipo, String cnpj,
                                      String razaoSocial, String plano, String mensalidade) throws BikeshareException {
        validarCadastro(email, tipo, UsuarioPessoaJuridica.TIPO);
        Plano p = planoInformado(plano);
        BigDecimal m = mensalidadeInformada(p, plano, mensalidade);
        return registrar(new UsuarioPessoaJuridica(estado.novoIdUsuario(), nome, email, senha, p, m,
                cnpj, razaoSocial));
    }

    private void validarCadastro(String email, String tipoInformado, String tipoEsperado) throws BikeshareException {
        validarEmailLivre(email, null);
        if (!tipoEsperado.equals(tipoInformado)) {
            throw new TipoInvalidoException();
        }
    }

    private String registrar(Usuario usuario) {
        estado.adicionar(usuario);
        return usuario.getId();
    }

    private Plano planoInformado(String plano) throws BikeshareException {
        return estado.buscarPlano(plano == null ? EstadoSistema.PLANO_AVULSO : plano);
    }

    private BigDecimal mensalidadeInformada(Plano p, String plano, String mensalidade) throws BikeshareException {
        return plano == null ? null : p.lerMensalidadeContratada(mensalidade);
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
        Usuario u = Validador.presente(estado.procurarUsuarioPorEmail(email), UsuarioNaoExisteException::new);
        return u.getId();
    }

    /** Altera nome, email, senha ou plano, recarrega saldo, ou escolhe saldo pré-carregado. */
    public void alterar(String idUsuario, String atributo, String valor) throws BikeshareException {
        Usuario u = estado.buscarUsuario(idUsuario);
        switch (atributo) {
            case "nome" -> u.alterarNome(valor);
            case "email" -> alterarEmail(u, valor);
            case "senha" -> u.alterarSenha(valor);
            case "plano" -> u.alterarPlano(estado.buscarPlano(valor));
            case "saldo" -> u.recarregarSaldo(valor);
            case "metodoPagamento" -> alterarMetodoPagamento(u, valor);
            default -> throw new AtributoNaoAlteravelException();
        }
    }

    private void alterarEmail(Usuario u, String email) throws BikeshareException {
        validarEmailLivre(email, u);
        u.alterarEmail(email);
    }

    /** Altera o método de pagamento com dados extras (pix: chave; cartão: número e validade). */
    public void alterarMetodoPagamento(String idUsuario, String atributo, String metodo, String... dados)
            throws BikeshareException {
        Usuario u = estado.buscarUsuario(idUsuario);
        if (!"metodoPagamento".equals(atributo)) {
            throw new AtributoNaoAlteravelException();
        }
        alterarMetodoPagamento(u, metodo, dados);
    }

    private void alterarMetodoPagamento(Usuario u, String metodo, String... dados) throws BikeshareException {
        u.alterarMetodoPagamento(TipoMetodoPagamento.criar(metodo, u.getCarteira(), dados));
    }

    /** Remove o usuário, desde que ele não tenha aluguel em andamento. */
    public void remover(String idUsuario) throws BikeshareException {
        Usuario u = estado.buscarUsuario(idUsuario);
        if (u.temAluguelEmAndamento()) {
            throw new RemocaoUsuarioComAluguelException();
        }
        estado.remover(u);
    }
}
