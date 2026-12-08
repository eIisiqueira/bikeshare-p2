package br.ufal.ic.p2.bikeshare.excecao.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class AluguelEmAndamentoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public AluguelEmAndamentoException() {
        super("Aluguel ainda esta em andamento.");
    }
}
