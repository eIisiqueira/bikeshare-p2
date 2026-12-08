package br.ufal.ic.p2.bikeshare.excecao.plano;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ValorMinutoExcedenteNuloException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorMinutoExcedenteNuloException() {
        super("Valor do minuto excedente nao pode ser nulo.");
    }
}
