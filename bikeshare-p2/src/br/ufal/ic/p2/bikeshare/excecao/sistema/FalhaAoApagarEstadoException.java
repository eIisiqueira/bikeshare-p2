package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FalhaAoApagarEstadoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FalhaAoApagarEstadoException(Throwable causa) {
        super("Falha ao apagar o estado salvo do sistema.", causa);
    }
}
