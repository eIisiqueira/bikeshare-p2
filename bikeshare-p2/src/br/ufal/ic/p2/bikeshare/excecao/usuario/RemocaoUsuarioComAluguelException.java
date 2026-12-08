package br.ufal.ic.p2.bikeshare.excecao.usuario;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class RemocaoUsuarioComAluguelException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public RemocaoUsuarioComAluguelException() {
        super("Nao e possivel remover usuario com aluguel em andamento.");
    }
}
