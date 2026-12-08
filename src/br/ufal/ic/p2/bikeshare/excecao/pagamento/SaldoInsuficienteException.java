package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class SaldoInsuficienteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public SaldoInsuficienteException() {
        super("Saldo insuficiente.");
    }
}
