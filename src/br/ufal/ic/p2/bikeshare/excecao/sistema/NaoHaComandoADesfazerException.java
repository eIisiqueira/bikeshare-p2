package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NaoHaComandoADesfazerException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NaoHaComandoADesfazerException() {
        super("Nao ha comando a desfazer.");
    }
}
