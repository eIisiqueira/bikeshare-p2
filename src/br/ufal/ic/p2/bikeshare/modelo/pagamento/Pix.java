package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.ChavePixNulaException;

/** Pagamento por Pix: guarda a chave. */
public class Pix extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private final String chave;

    public Pix(String chave) throws ChavePixNulaException {
        this.chave = Validador.obrigatorio(chave, ChavePixNulaException::new).trim();
    }

    @Override
    public String getNome() {
        return "pix";
    }

    @Override
    public String getChavePix() {
        return chave;
    }
}
