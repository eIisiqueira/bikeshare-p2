package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class UsuarioNaoUsaPixException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public UsuarioNaoUsaPixException() {
        super("Usuario nao usa pix.");
    }
}
