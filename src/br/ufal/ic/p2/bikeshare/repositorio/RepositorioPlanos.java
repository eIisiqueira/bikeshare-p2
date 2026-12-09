package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoInvalidoException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

/**
 * Planos de tarifação, indexados pelo nome. Nome vazio ou desconhecido é "plano inválido".
 * Os planos padrão (avulso e assinante) são cadastrados por {@link EstadoSistema}.
 */
public final class RepositorioPlanos extends Repositorio<Plano> {
    private static final long serialVersionUID = 1L;
    public static final String AVULSO = "avulso";
    public static final String ASSINANTE = "assinante";

    @Override
    protected String chaveDe(Plano plano) {
        return plano.getNome();
    }

    @Override
    protected BikeshareException chaveVazia() {
        return new PlanoInvalidoException();
    }

    @Override
    protected BikeshareException naoEncontrado() {
        return new PlanoInvalidoException();
    }
}
