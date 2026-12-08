package br.ufal.ic.p2.bikeshare.excecao.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;

public class MetodoPagamentoNaoCadastradoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public MetodoPagamentoNaoCadastradoException() {
        super("Metodo de pagamento nao cadastrado.");
    }
}
