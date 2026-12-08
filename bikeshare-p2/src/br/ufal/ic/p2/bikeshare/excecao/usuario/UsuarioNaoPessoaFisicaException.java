package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class UsuarioNaoPessoaFisicaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public UsuarioNaoPessoaFisicaException() {
        super("Usuario nao eh pessoa fisica.");
    }
}
