package br.ufal.ic.p2.bikeshare.servico.atributo;

import br.ufal.ic.p2.bikeshare.conversao.Datas;
import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;

/**
 * Atributos de aluguel consultáveis por {@code getAtributoAluguel}. Os dados da devolução
 * (fim, destino e valor) só existem depois que o aluguel sai de "em andamento": o próprio
 * aluguel recusa a consulta antes disso.
 */
public final class AtributosAluguel {

    private static final TabelaDeAtributos<Aluguel> TABELA = new TabelaDeAtributos<Aluguel>()
            .com("estado", aluguel -> aluguel.getEstado().toString())
            .com("usuario", aluguel -> aluguel.getUsuario().getId())
            .com("bicicleta", aluguel -> aluguel.getBicicleta().getId())
            .com("estacaoOrigem", aluguel -> aluguel.getEstacaoOrigem().getId())
            .com("inicio", aluguel -> Datas.formatar(aluguel.getInicio()))
            .com("fim", aluguel -> Datas.formatar(aluguel.getFim()))
            .com("estacaoDestino", aluguel -> aluguel.getEstacaoDestino().getId())
            .com("valorCobrado", aluguel -> Formatador.dinheiro(aluguel.getValorCobrado()));

    private AtributosAluguel() {
    }

    /** @throws BikeshareException atributo inexistente ou dado de devolução de aluguel em andamento */
    public static String ler(Aluguel aluguel, String atributo) throws BikeshareException {
        return TABELA.ler(aluguel, atributo);
    }
}
