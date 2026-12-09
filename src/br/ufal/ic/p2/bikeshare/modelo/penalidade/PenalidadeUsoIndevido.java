package br.ufal.ic.p2.bikeshare.modelo.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

import java.math.BigDecimal;

/** Penalidade lançada pelo operador por uso indevido do serviço, com valor informado. */
public class PenalidadeUsoIndevido extends Penalidade {
    private static final long serialVersionUID = 1L;

    public PenalidadeUsoIndevido(BigDecimal valor, String motivo) throws BikeshareException {
        super(valor, motivo);
    }

    @Override
    public String getTipo() {
        return TipoPenalidade.USO_INDEVIDO.toString();
    }
}
