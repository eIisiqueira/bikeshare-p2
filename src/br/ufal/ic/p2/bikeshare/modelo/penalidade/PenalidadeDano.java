package br.ufal.ic.p2.bikeshare.modelo.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

import java.math.BigDecimal;

/** Penalidade lançada pelo operador por dano à bicicleta, com valor informado. */
public class PenalidadeDano extends Penalidade {
    private static final long serialVersionUID = 1L;

    public PenalidadeDano(BigDecimal valor, String motivo) throws BikeshareException {
        super(valor, motivo);
    }

    @Override
    public String getTipo() {
        return TipoPenalidade.DANO.toString();
    }
}
