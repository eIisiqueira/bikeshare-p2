package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DefeitoEmBicicletaEmUsoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DefeitoEmBicicletaEmUsoException() {
        super("Nao e possivel lancar defeito em bicicleta em uso.");
    }
}
