package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MensalidadeNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MensalidadeNulaException() {
        super("Mensalidade nao pode ser nula.");
    }
}
