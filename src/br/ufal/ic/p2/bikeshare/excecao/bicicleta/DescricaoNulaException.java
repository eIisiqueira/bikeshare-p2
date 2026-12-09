package br.ufal.ic.p2.bikeshare.excecao.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class DescricaoNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public DescricaoNulaException() {
        super("Descricao nao pode ser nula.");
    }
}
