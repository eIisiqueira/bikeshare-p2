package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.IdAluguelNuloException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;

import java.util.Collection;

/** Aluguéis (corridas) registrados, com ids A1, A2, ... */
public final class RepositorioAlugueis extends RepositorioComId<Aluguel> {
    private static final long serialVersionUID = 1L;

    public RepositorioAlugueis() {
        super("A");
    }

    @Override
    protected String chaveDe(Aluguel aluguel) {
        return aluguel.getId();
    }

    @Override
    protected BikeshareException chaveVazia() {
        return new IdAluguelNuloException();
    }

    @Override
    protected BikeshareException naoEncontrado() {
        return new AluguelNaoExisteException();
    }

    /** Todos os aluguéis registrados, na ordem em que foram iniciados, somente para leitura. */
    public Collection<Aluguel> listar() {
        return todos();
    }
}
