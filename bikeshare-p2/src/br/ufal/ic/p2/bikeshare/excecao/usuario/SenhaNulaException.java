package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class SenhaNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public SenhaNulaException() {
        super("Senha nao pode ser nula.");
    }
}
