package br.ufal.ic.p2.bikeshare.excecao.entrada;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class AtributoNaoAlteravelException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public AtributoNaoAlteravelException() {
        super("Atributo nao pode ser alterado.");
    }
}
