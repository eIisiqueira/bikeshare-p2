package br.ufal.ic.p2.bikeshare.excecao.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MotivoNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MotivoNuloException() {
        super("Motivo nao pode ser nulo.");
    }
}
