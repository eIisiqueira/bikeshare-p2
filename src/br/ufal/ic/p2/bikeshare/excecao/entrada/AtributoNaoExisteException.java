package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class AtributoNaoExisteException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public AtributoNaoExisteException() {
        super("Atributo nao existe.");
    }
}
