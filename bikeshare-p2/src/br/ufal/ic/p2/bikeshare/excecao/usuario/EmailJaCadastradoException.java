package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class EmailJaCadastradoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public EmailJaCadastradoException() {
        super("Email ja cadastrado.");
    }
}
