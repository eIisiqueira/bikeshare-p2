package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class PlanoJaExisteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public PlanoJaExisteException() {
        super("Plano ja existe.");
    }
}
