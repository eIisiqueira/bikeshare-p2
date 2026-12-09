package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.IdEstacaoNuloException;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;

/** Estações cadastradas, com ids E1, E2, ... */
public final class RepositorioEstacoes extends RepositorioComId<Estacao> {
    private static final long serialVersionUID = 1L;

    public RepositorioEstacoes() {
        super("E");
    }

    @Override
    protected String chaveDe(Estacao estacao) {
        return estacao.getId();
    }

    @Override
    protected BikeshareException chaveVazia() {
        return new IdEstacaoNuloException();
    }

    @Override
    protected BikeshareException naoEncontrado() {
        return new EstacaoNaoExisteException();
    }
}
