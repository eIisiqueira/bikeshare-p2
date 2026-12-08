package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FranquiaNegativaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FranquiaNegativaException() {
        super("Franquia deve ser nao-negativa.");
    }
}
