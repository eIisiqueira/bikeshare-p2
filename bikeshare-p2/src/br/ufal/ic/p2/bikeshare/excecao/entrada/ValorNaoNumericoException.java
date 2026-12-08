package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorNaoNumericoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorNaoNumericoException() {
        super("Valor deve ser numerico.");
    }
}
