package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorComCasasDecimaisDemaisException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorComCasasDecimaisDemaisException() {
        super("Valor deve ter no maximo duas casas decimais.");
    }
}
