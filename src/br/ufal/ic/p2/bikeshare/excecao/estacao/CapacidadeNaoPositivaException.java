package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class CapacidadeNaoPositivaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CapacidadeNaoPositivaException() {
        super("Capacidade deve ser positiva.");
    }
}
