package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaForaDaEstacaoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaForaDaEstacaoException() {
        super("Bicicleta nao esta nesta estacao.");
    }
}
