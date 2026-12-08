package br.ufal.ic.p2.bikeshare.excecao.estacao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class EstacaoSemVagasException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public EstacaoSemVagasException() {
        super("Estacao sem vagas disponiveis.");
    }
}
