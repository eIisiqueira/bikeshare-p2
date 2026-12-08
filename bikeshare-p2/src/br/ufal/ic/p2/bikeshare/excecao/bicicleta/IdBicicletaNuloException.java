package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class IdBicicletaNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public IdBicicletaNuloException() {
        super("Identificacao da bicicleta nao pode ser nula.");
    }
}
