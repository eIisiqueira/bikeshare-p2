package br.ufal.ic.p2.bikeshare.servico.atributo;

import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

/**
 * Resumo do histórico de aluguéis de um usuário, consultável por {@code getHistoricoAlugueis}.
 * Sem atributo, a consulta responde a {@link #PADRAO quantidade} de corridas.
 */
public final class AtributosHistorico {
    /** Atributo respondido quando o comando não informa nenhum. */
    public static final String PADRAO = "quantidade";

    private static final TabelaDeAtributos<Usuario> TABELA = new TabelaDeAtributos<Usuario>()
            .com(PADRAO, usuario -> String.valueOf(usuario.getQuantidadeDeAlugueis()))
            .com("totalGasto", usuario -> Formatador.dinheiro(usuario.getTotalGasto()));

    private AtributosHistorico() {
    }

    /** @throws BikeshareException se o atributo não existe */
    public static String ler(Usuario usuario, String atributo) throws BikeshareException {
        return TABELA.ler(usuario, atributo);
    }
}
