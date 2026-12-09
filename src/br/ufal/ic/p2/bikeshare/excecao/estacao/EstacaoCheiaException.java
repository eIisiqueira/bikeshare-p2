package br.ufal.ic.p2.bikeshare.excecao.estacao;

/** Falta de vaga na devolução de uma bicicleta. */
public class EstacaoCheiaException extends FaltaDeVagaException {
    private static final long serialVersionUID = 1L;

    public EstacaoCheiaException() {
        super("Estacao cheia.");
    }
}
