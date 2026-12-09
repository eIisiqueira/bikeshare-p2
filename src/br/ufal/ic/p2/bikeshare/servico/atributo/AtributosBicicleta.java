package br.ufal.ic.p2.bikeshare.servico.atributo;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;

/** Atributos de bicicleta consultáveis por {@code getAtributoBicicleta}. */
public final class AtributosBicicleta {
    private static final String SEM_ESTACAO = "nenhuma";
    private static final String SEM_DEFEITO = "nenhum";

    private static final TabelaDeAtributos<Bicicleta> TABELA = new TabelaDeAtributos<Bicicleta>()
            .com("tipo", Bicicleta::getTipo)
            .com("estado", bicicleta -> bicicleta.getEstado().toString())
            .com("estacao", bicicleta -> bicicleta.getEstacao().map(Estacao::getId).orElse(SEM_ESTACAO))
            .com("nivelBateria", bicicleta -> String.valueOf(bicicleta.getNivelBateria()))
            .com("defeito", bicicleta -> bicicleta.getDefeito().orElse(SEM_DEFEITO));

    private AtributosBicicleta() {
    }

    /** @throws BikeshareException atributo inexistente ou que não se aplica a esta bicicleta */
    public static String ler(Bicicleta bicicleta, String atributo) throws BikeshareException {
        return TABELA.ler(bicicleta, atributo);
    }
}
