package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DataNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DataNulaException() {
        super("Data nao pode ser nula.");
    }
}
