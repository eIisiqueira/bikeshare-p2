package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;

/**
 * Guarda as entidades de um assunto, indexadas pela chave de cada uma, e as encontra.
 * <p>
 * Só guarda e encontra: nenhuma regra de negócio fica aqui. O mapa interno nunca sai
 * da classe; quem precisa de uma entidade pede pela chave.
 *
 * @param <T> tipo da entidade guardada
 */
public abstract class Repositorio<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<String, T> itens = new LinkedHashMap<>();

    /** Chave pela qual a entidade é guardada e buscada (ex.: o id). */
    protected abstract String chaveDe(T item);

    /** Erro quando a chave pedida está vazia. */
    protected abstract BikeshareException chaveVazia();

    /** Erro quando não há entidade com a chave pedida. */
    protected abstract BikeshareException naoEncontrado();

    public void adicionar(T item) {
        itens.put(chaveDe(item), item);
    }

    public void remover(T item) {
        itens.remove(chaveDe(item));
    }

    public boolean existe(String chave) {
        return itens.containsKey(chave);
    }

    /** @throws BikeshareException chave vazia ou sem entidade correspondente */
    public T buscar(String chave) throws BikeshareException {
        if (Validador.vazio(chave)) {
            throw chaveVazia();
        }
        T item = itens.get(chave);
        if (item == null) {
            throw naoEncontrado();
        }
        return item;
    }

    /** Todas as entidades, na ordem de cadastro, somente para leitura. */
    protected Collection<T> todos() {
        return Collections.unmodifiableCollection(itens.values());
    }

    /** Passa a ter exatamente o conteúdo de outro repositório (usado ao restaurar e ao zerar). */
    protected void restaurar(Repositorio<T> outro) {
        itens.clear();
        itens.putAll(outro.itens);
    }
}
