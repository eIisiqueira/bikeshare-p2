package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValidadeCartaoNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValidadeCartaoNulaException() {
        super("Validade do cartao nao pode ser nula.");
    }
}
