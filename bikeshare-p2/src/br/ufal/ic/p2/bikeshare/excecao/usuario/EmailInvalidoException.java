package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class EmailInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public EmailInvalidoException() {
        super("Email invalido.");
    }
}
