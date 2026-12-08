package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DataInvalidaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DataInvalidaException() {
        super("Data invalida.");
    }
}
