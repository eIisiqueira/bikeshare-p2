package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaJaExisteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaJaExisteException() {
        super("Bicicleta ja existe.");
    }
}
