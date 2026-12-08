package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class UsuarioNaoPessoaJuridicaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public UsuarioNaoPessoaJuridicaException() {
        super("Usuario nao eh pessoa juridica.");
    }
}
