package br.ufal.ic.p2.bikeshare.repositorio;

/**
 * Repositório que também gera os ids das suas entidades, em sequência e com um prefixo
 * (ex.: U1, U2, ... para usuários). O contador é salvo junto com as entidades.
 *
 * @param <T> tipo da entidade guardada
 */
public abstract class RepositorioComId<T> extends Repositorio<T> {
    private static final long serialVersionUID = 1L;

    private final String prefixo;
    private int proximo = 1;

    protected RepositorioComId(String prefixo) {
        this.prefixo = prefixo;
    }

    /** Próximo id livre; cada chamada consome um número. */
    public String novoId() {
        return prefixo + proximo++;
    }

    /** Restaura as entidades e também o contador de ids. */
    protected void restaurar(RepositorioComId<T> outro) {
        super.restaurar(outro);
        proximo = outro.proximo;
    }
}
