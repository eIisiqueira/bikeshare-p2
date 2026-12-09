package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

/**
 * A estação não tem vaga livre para receber uma bicicleta.
 * <p>
 * É a mesma situação no cadastro de bicicleta e na devolução, mas os testes pedem mensagens
 * diferentes em cada caso, por isso há uma subclasse para cada:
 * {@link EstacaoSemVagasException} (cadastro) e {@link EstacaoCheiaException} (devolução).
 */
public abstract class FaltaDeVagaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    protected FaltaDeVagaException(String mensagem) {
        super(mensagem);
    }
}
