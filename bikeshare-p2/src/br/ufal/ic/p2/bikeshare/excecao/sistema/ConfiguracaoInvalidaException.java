package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ConfiguracaoInvalidaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ConfiguracaoInvalidaException(Throwable causa) {
        super("Arquivo de configuracao invalido.", causa);
    }
}
