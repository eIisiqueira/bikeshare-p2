package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NomeNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NomeNuloException() {
        super("Nome nao pode ser nulo.");
    }
}
