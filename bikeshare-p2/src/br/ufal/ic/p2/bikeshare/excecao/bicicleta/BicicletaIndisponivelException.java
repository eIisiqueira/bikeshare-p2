package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaIndisponivelException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaIndisponivelException() {
        super("Bicicleta nao esta disponivel.");
    }
}
