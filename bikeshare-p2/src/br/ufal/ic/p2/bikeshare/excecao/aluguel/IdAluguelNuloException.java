package br.ufal.ic.p2.bikeshare.excecao.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class IdAluguelNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public IdAluguelNuloException() {
        super("Identificacao do aluguel nao pode ser nula.");
    }
}
