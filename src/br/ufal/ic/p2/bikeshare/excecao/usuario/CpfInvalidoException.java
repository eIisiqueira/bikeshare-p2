package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CpfInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CpfInvalidoException() {
        super("CPF invalido.");
    }
}
