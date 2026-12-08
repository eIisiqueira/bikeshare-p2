package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValidadeCartaoInvalidaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValidadeCartaoInvalidaException() {
        super("Validade do cartao invalida.");
    }
}
