package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NivelBateriaNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NivelBateriaNuloException() {
        super("Nivel de bateria nao pode ser nulo.");
    }
}
