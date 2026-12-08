package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class IdEstacaoNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public IdEstacaoNuloException() {
        super("Identificacao da estacao nao pode ser nula.");
    }
}
