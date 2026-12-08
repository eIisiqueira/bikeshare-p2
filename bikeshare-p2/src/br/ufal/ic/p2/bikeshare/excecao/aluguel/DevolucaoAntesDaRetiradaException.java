package br.ufal.ic.p2.bikeshare.excecao.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DevolucaoAntesDaRetiradaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DevolucaoAntesDaRetiradaException() {
        super("Data de devolucao anterior a data de retirada.");
    }
}
