package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class RazaoSocialNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public RazaoSocialNulaException() {
        super("Razao social nao pode ser nula.");
    }
}
