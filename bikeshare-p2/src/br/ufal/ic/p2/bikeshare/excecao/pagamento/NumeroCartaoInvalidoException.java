package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NumeroCartaoInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NumeroCartaoInvalidoException() {
        super("Numero do cartao invalido.");
    }
}
