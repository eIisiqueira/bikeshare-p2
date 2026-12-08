package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NivelBateriaInsuficienteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NivelBateriaInsuficienteException() {
        super("Nivel de bateria insuficiente.");
    }
}
