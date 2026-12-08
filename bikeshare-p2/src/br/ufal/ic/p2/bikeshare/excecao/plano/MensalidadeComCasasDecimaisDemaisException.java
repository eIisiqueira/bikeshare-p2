package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MensalidadeComCasasDecimaisDemaisException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MensalidadeComCasasDecimaisDemaisException() {
        super("Mensalidade deve ter no maximo duas casas decimais.");
    }
}
