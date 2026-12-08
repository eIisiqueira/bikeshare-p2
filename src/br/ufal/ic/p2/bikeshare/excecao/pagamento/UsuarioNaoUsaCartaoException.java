package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class UsuarioNaoUsaCartaoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public UsuarioNaoUsaCartaoException() {
        super("Usuario nao usa cartao.");
    }
}
