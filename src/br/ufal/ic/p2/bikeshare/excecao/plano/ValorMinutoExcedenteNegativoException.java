package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorMinutoExcedenteNegativoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorMinutoExcedenteNegativoException() {
        super("Valor do minuto excedente deve ser nao-negativo.");
    }
}
