package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class PlanoSemMensalidadeException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public PlanoSemMensalidadeException() {
        super("Plano nao possui mensalidade.");
    }
}
