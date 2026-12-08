package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class ChavePixNulaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ChavePixNulaException() {
        super("Chave pix nao pode ser nula.");
    }
}
