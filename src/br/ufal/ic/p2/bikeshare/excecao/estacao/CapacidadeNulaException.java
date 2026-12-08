package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CapacidadeNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CapacidadeNulaException() {
        super("Capacidade nao pode ser nula.");
    }
}
