package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaNaoEmManutencaoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaNaoEmManutencaoException() {
        super("Bicicleta nao esta em manutencao.");
    }
}
