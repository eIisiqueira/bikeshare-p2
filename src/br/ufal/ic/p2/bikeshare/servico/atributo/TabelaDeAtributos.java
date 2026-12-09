package br.ufal.ic.p2.bikeshare.servico.atributo;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoExisteException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Liga o nome de um atributo, como ele vem nos comandos (ex.: {@code "nome"}, {@code "estado"}),
 * ao jeito de ler esse valor numa entidade e escrevê-lo no formato esperado pelos testes.
 * <p>
 * Assim os modelos não conhecem os nomes usados nos comandos nem a formatação da saída:
 * eles só oferecem getters. Um atributo novo é uma linha a mais na tabela.
 *
 * @param <T> tipo da entidade consultada
 */
public final class TabelaDeAtributos<T> {

    /** Lê um atributo da entidade, já formatado. */
    @FunctionalInterface
    public interface Leitor<T> {
        String ler(T alvo) throws BikeshareException;
    }

    private final Map<String, Leitor<T>> leitores = new LinkedHashMap<>();

    /** Registra um atributo; devolve a própria tabela para encadear os registros. */
    public TabelaDeAtributos<T> com(String nome, Leitor<T> leitor) {
        leitores.put(nome, leitor);
        return this;
    }

    /**
     * Lê o atributo indicado.
     *
     * @throws AtributoNaoExisteException se não há atributo com esse nome
     * @throws BikeshareException         se o atributo não se aplica a esta entidade
     */
    public String ler(T alvo, String nome) throws BikeshareException {
        Leitor<T> leitor = nome == null ? null : leitores.get(nome);
        return Validador.presente(leitor, AtributoNaoExisteException::new).ler(alvo);
    }
}
