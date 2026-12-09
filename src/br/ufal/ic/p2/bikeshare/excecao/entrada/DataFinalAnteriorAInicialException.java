package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DataFinalAnteriorAInicialException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DataFinalAnteriorAInicialException() {
        super("Data final anterior a data inicial.");
    }
}
