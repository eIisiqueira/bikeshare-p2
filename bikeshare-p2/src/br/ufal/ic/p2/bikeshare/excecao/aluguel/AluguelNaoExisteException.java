package br.ufal.ic.p2.bikeshare.excecao.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class AluguelNaoExisteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public AluguelNaoExisteException() {
        super("Aluguel nao existe.");
    }
}
