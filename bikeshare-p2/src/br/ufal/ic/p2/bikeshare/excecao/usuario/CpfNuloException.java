package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CpfNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CpfNuloException() {
        super("CPF nao pode ser nulo.");
    }
}
