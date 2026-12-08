package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MensalidadeNaoNumericaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MensalidadeNaoNumericaException() {
        super("Mensalidade deve ser numerica.");
    }
}
