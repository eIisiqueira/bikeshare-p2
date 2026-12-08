package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorNuloException() {
        super("Valor nao pode ser nulo.");
    }
}
