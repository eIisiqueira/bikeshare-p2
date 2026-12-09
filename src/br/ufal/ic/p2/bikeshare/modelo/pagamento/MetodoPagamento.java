package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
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

    /** Número do cartão; só o cartão responde, os outros métodos recusam. */
    public String getNumeroCartao() throws BikeshareException {
        throw new UsuarioNaoUsaCartaoException();
    }

    /** Validade do cartão (MM/AAAA); só o cartão responde. */
    public String getValidadeCartao() throws BikeshareException {
        throw new UsuarioNaoUsaCartaoException();
    }

    /** Chave pix; só o pix responde. */
    public String getChavePix() throws BikeshareException {
        throw new UsuarioNaoUsaPixException();
    }

    /** Saldo disponível; só o saldo pré-carregado responde. */
    public BigDecimal getSaldo() throws BikeshareException {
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
