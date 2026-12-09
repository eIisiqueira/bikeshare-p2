package br.ufal.ic.p2.bikeshare.modelo.aluguel;

import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoEmAndamentoException;

/**
 * Estados do aluguel (diagrama do PDF), no padrão State: cada estado decide o que o aluguel
 * pode fazer nele, em vez de o {@link Aluguel} perguntar "em que estado estou?".
 * <p>
 * Em andamento, o aluguel pode ser devolvido, mas ainda não tem dados de devolução.
 * Nos estados finais (finalizado, cancelado, expirado) é o contrário.
 */
public enum EstadoAluguel {
    EM_ANDAMENTO("emAndamento") {
        @Override
        public void validarDevolucao() {
            // pode ser devolvido
        }

        @Override
        public void validarDadosDeDevolucao() throws AluguelEmAndamentoException {
            throw new AluguelEmAndamentoException();
        }
    },
    FINALIZADO("finalizado"),
    CANCELADO("cancelado"),
    EXPIRADO("expirado");

    private final String token;

    EstadoAluguel(String token) {
        this.token = token;
    }

    /** @throws AluguelNaoEmAndamentoException se o aluguel já foi encerrado */
    public void validarDevolucao() throws AluguelNaoEmAndamentoException {
        throw new AluguelNaoEmAndamentoException();
    }

    /** @throws AluguelEmAndamentoException se ainda não há fim, destino nem valor cobrado */
    public void validarDadosDeDevolucao() throws AluguelEmAndamentoException {
        // estados finais já têm os dados da devolução
    }

    @Override
    public String toString() {
        return token;
    }
}
