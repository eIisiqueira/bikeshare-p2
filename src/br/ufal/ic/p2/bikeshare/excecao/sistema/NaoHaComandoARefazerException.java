package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class NaoHaComandoARefazerException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NaoHaComandoARefazerException() {
        super("Nao ha comando a refazer.");
    }
}
