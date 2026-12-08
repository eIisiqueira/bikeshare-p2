package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CapacidadeNaoNumericaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CapacidadeNaoNumericaException() {
        super("Capacidade deve ser numerica.");
    }
}
