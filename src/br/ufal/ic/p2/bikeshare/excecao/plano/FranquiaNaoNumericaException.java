package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FranquiaNaoNumericaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FranquiaNaoNumericaException() {
        super("Franquia deve ser numerica.");
    }
}
