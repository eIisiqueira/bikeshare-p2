package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FalhaAoCarregarEstadoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FalhaAoCarregarEstadoException(Throwable causa) {
        super("Falha ao carregar o estado salvo do sistema.", causa);
    }
}
