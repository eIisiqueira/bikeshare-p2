package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class EmailNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public EmailNuloException() {
        super("Email nao pode ser nulo.");
    }
}
