package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CnpjNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CnpjNuloException() {
        super("CNPJ nao pode ser nulo.");
    }
}
