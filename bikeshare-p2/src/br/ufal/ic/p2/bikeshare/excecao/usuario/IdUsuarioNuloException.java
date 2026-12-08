package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class IdUsuarioNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public IdUsuarioNuloException() {
        super("Identificacao do usuario nao pode ser nula.");
    }
}
