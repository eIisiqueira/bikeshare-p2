package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class FalhaAoSalvarEstadoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public FalhaAoSalvarEstadoException(Throwable causa) {
        super("Falha ao salvar o estado do sistema.", causa);
    }
}
