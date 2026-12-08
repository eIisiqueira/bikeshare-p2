package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CnpjInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CnpjInvalidoException() {
        super("CNPJ invalido.");
    }
}
