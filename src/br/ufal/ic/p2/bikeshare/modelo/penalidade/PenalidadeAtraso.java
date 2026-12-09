package br.ufal.ic.p2.bikeshare.modelo.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

import java.math.BigDecimal;

/**
 * Penalidade automática de um aluguel que passou do tempo máximo de uso (regra de negócio 5).
 * O valor é fixo e vem da configuração ({@code penalidadeAtraso}); não pode ser lançada pelo operador.
 */
public class PenalidadeAtraso extends Penalidade {
    private static final long serialVersionUID = 1L;
    private static final String MOTIVO = "Aluguel expirado: tempo maximo de uso excedido";

    public PenalidadeAtraso(BigDecimal valorConfigurado) throws BikeshareException {
        super(valorConfigurado, MOTIVO);
    }

    @Override
    public String getTipo() {
        return "atraso";
    }
}
