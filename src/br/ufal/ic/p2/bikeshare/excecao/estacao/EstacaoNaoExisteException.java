package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class EstacaoNaoExisteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public EstacaoNaoExisteException() {
        super("Estacao nao existe.");
    }
}
