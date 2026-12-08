package br.ufal.ic.p2.bikeshare.excecao.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class AluguelNaoEmAndamentoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public AluguelNaoEmAndamentoException() {
        super("Aluguel nao esta em andamento.");
    }
}
