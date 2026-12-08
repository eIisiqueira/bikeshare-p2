package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorNaoPositivoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorNaoPositivoException() {
        super("Valor deve ser positivo.");
    }
}
