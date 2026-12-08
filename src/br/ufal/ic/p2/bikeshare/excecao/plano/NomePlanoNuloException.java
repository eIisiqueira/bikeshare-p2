package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NomePlanoNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NomePlanoNuloException() {
        super("Nome do plano nao pode ser nulo.");
    }
}
