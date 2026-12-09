package br.ufal.ic.p2.bikeshare.modelo.penalidade;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNaoPositivoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNuloException;
import br.ufal.ic.p2.bikeshare.excecao.penalidade.MotivoNuloException;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Penalidade não quitada de um usuário (US13). Enquanto houver alguma, o usuário fica
 * inadimplente e não pode iniciar novas corridas.
 * <p>
 * Cada tipo é uma subclasse: {@link PenalidadeAtraso} é lançada pelo sistema quando um aluguel
 * expira; {@link PenalidadeDano} e {@link PenalidadeUsoIndevido} são lançadas pelo operador.
 * O usuário trata todas do mesmo jeito: só soma os valores.
 */
public abstract class Penalidade implements Serializable {
    private static final long serialVersionUID = 1L;

    private final BigDecimal valor;
    private final String motivo;

    /** @throws BikeshareException valor ausente ou não positivo, ou motivo vazio (nesta ordem) */
    protected Penalidade(BigDecimal valor, String motivo) throws BikeshareException {
        Validador.presente(valor, ValorNuloException::new);
        if (valor.signum() <= 0) {
            throw new ValorNaoPositivoException();
        }
        this.motivo = Validador.obrigatorio(motivo, MotivoNuloException::new);
        this.valor = valor;
    }

    /** Token do tipo de penalidade: {@code atraso}, {@code dano} ou {@code usoIndevido}. */
    public abstract String getTipo();

    public BigDecimal getValor() { return valor; }
    public String getMotivo() { return motivo; }
}
