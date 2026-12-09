package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FranquiaNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FranquiaNulaException() {
        super("Franquia nao pode ser nula.");
    }
}
