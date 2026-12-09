package br.ufal.ic.p2.bikeshare.excecao.estacao;

/** Falta de vaga no cadastro de uma bicicleta nova na estação. */
public class EstacaoSemVagasException extends FaltaDeVagaException {
    private static final long serialVersionUID = 1L;

    public EstacaoSemVagasException() {
        super("Estacao sem vagas disponiveis.");
    }
}
