package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaJaEmManutencaoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaJaEmManutencaoException() {
        super("Bicicleta ja esta em manutencao.");
    }
}
