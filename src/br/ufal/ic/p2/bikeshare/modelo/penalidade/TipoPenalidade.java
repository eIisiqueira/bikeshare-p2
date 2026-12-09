package br.ufal.ic.p2.bikeshare.modelo.penalidade;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.penalidade.TipoPenalidadeInvalidoException;

import java.math.BigDecimal;

/**
 * Tipos de penalidade que o operador pode lançar com {@code lancaPenalidade}, e como criar cada uma.
 * O atraso não está aqui de propósito: ele só é lançado pelo sistema, quando um aluguel expira.
 */
public enum TipoPenalidade {
    DANO("dano") {
        @Override
        public Penalidade criar(BigDecimal valor, String motivo) throws BikeshareException {
            return new PenalidadeDano(valor, motivo);
        }
    },
    USO_INDEVIDO("usoIndevido") {
        @Override
        public Penalidade criar(BigDecimal valor, String motivo) throws BikeshareException {
            return new PenalidadeUsoIndevido(valor, motivo);
        }
    };

    private final String token;

    TipoPenalidade(String token) {
        this.token = token;
    }

    /** Cria a penalidade deste tipo. @throws BikeshareException valor ou motivo inválidos */
    public abstract Penalidade criar(BigDecimal valor, String motivo) throws BikeshareException;

    /**
     * Tipo pelo token do comando, diferenciando maiúsculas ("Dano" não é aceito).
     *
     * @throws TipoPenalidadeInvalidoException se o token não for de um tipo lançável pelo operador
     */
    public static TipoPenalidade de(String token) throws TipoPenalidadeInvalidoException {
        for (TipoPenalidade tipo : values()) {
            if (tipo.token.equals(token)) {
                return tipo;
            }
        }
        throw new TipoPenalidadeInvalidoException();
    }

    @Override
    public String toString() {
        return token;
    }
}
