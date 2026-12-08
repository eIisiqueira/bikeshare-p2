package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.UsuarioNaoUsaCartaoException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.UsuarioNaoUsaPixException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.UsuarioNaoUsaSaldoException;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Forma de pagamento do usuário.
 * <p>
 * A classe base dá o comportamento "não se aplica" para os dados de cada subtipo
 * (número do cartão, chave pix, saldo). Cada subclasse sobrescreve só o que é dela,
 * e o sistema nunca precisa perguntar "que tipo de pagamento é esse?".
 */
public abstract class MetodoPagamento implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Token exibido em {@code getAtributoUsuario ... atributo=metodoPagamento}. */
    public abstract String getNome();

    /**
     * Atributos do usuário que pertencem ao método de pagamento.
     *
     * @throws BikeshareException se o atributo não existe ou não se aplica a este método
     */
    public String getAtributo(String atributo) throws BikeshareException {
        return switch (atributo) {
            case "metodoPagamento" -> getNome();
            case "numeroCartao" -> getNumeroCartao();
            case "validadeCartao" -> getValidadeCartao();
            case "chavePix" -> getChavePix();
            case "saldo" -> Formatador.dinheiro(getSaldo());
            default -> throw new AtributoNaoExisteException();
        };
    }

    protected String getNumeroCartao() throws BikeshareException {
        throw new UsuarioNaoUsaCartaoException();
    }

    protected String getValidadeCartao() throws BikeshareException {
        throw new UsuarioNaoUsaCartaoException();
    }

    protected String getChavePix() throws BikeshareException {
        throw new UsuarioNaoUsaPixException();
    }

    protected BigDecimal getSaldo() throws BikeshareException {
        throw new UsuarioNaoUsaSaldoException();
    }

    /** Recarga de saldo; só o saldo pré-carregado aceita. */
    public void recarregar(String valor) throws BikeshareException {
        throw new UsuarioNaoUsaSaldoException();
    }

    /** Verifica se o usuário pode iniciar uma corrida com este método. Padrão: pode. */
    public void validarRetirada() throws BikeshareException {
    }

    /** Efetiva a cobrança. Padrão: nada a fazer aqui (cobrança externa — cartão/pix). */
    public void cobrar(BigDecimal valor) throws BikeshareException {
    }
}
