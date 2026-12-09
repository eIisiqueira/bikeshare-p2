package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.IdBicicletaNuloException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;

/** Bicicletas cadastradas. O id vem do comando, então não há geração de ids aqui. */
public final class RepositorioBicicletas extends Repositorio<Bicicleta> {
    private static final long serialVersionUID = 1L;

    @Override
    protected String chaveDe(Bicicleta bicicleta) {
        return bicicleta.getId();
    }

    @Override
    protected BikeshareException chaveVazia() {
        return new IdBicicletaNuloException();
    }

    @Override
    protected BikeshareException naoEncontrado() {
        return new BicicletaNaoExisteException();
    }
}
