package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

/** Senha com menos caracteres que o mínimo exigido. */
public class SenhaCurtaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public SenhaCurtaException(int tamanhoMinimo) {
        super("Senha deve ter pelo menos " + tamanhoMinimo + " caracteres.");
    }
}
