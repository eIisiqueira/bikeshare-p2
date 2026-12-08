package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class UsuarioComAluguelEmAndamentoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public UsuarioComAluguelEmAndamentoException() {
        super("Usuario ja possui um aluguel em andamento.");
    }
}
