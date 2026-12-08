package br.ufal.ic.p2.bikeshare.excecao.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ConfiguracaoInvalidaException extends BikeshareException {
    private static final long serialVersionUID = 1L;
    private static final String MENSAGEM = "Arquivo de configuracao invalido.";

    public ConfiguracaoInvalidaException() {
        super(MENSAGEM);
    }

    public ConfiguracaoInvalidaException(Throwable causa) {
        super(MENSAGEM, causa);
    }
}
