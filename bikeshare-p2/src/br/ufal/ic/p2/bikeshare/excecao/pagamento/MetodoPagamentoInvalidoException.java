package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MetodoPagamentoInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MetodoPagamentoInvalidoException() {
        super("Valor de metodo de pagamento invalido.");
    }
}
