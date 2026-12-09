package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorMinutoExcedenteNaoNumericoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorMinutoExcedenteNaoNumericoException() {
        super("Valor do minuto excedente deve ser numerico.");
    }
}
