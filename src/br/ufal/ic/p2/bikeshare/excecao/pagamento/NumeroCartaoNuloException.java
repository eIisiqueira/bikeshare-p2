package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NumeroCartaoNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NumeroCartaoNuloException() {
        super("Numero do cartao nao pode ser nulo.");
    }
}
