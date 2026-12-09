package br.ufal.ic.p2.bikeshare.excecao.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class TipoPenalidadeInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public TipoPenalidadeInvalidoException() {
        super("Tipo de penalidade invalido.");
    }
}
