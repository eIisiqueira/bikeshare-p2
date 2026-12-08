package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.bicicleta.IdBicicletaNuloException;

/** Bicicleta convencional: usa todo o comportamento padrão de {@link Bicicleta}. */
public class BicicletaConvencional extends Bicicleta {
    private static final long serialVersionUID = 1L;

    public BicicletaConvencional(String id) throws IdBicicletaNuloException {
        super(id);
    }

    @Override
    public String getTipo() {
        return "convencional";
    }
}
