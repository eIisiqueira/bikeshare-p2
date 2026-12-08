package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaJaEstacionadaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaJaEstacionadaException() {
        super("Bicicleta ja esta em uma estacao.");
    }
}
