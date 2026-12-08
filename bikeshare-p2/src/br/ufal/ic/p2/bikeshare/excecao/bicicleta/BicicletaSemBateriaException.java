package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class BicicletaSemBateriaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public BicicletaSemBateriaException() {
        super("Bicicleta nao possui bateria.");
    }
}
