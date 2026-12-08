package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MensalidadeNegativaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MensalidadeNegativaException() {
        super("Mensalidade deve ser nao-negativa.");
    }
}
