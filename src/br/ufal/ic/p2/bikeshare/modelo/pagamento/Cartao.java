package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.NumeroCartaoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.NumeroCartaoNuloException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.ValidadeCartaoInvalidaException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.ValidadeCartaoNulaException;

/** Pagamento por cartão: guarda número e validade (MM/AAAA). */
public class Cartao extends MetodoPagamento {
    private static final long serialVersionUID = 1L;
    /** Só dígitos, separados ou não por espaço/hífen (ex.: "1111" ou "1234-5678-9012-3456"). */
    private static final String FORMATO_NUMERO = "\\d+([ -]\\d+)*";
    private static final String FORMATO_VALIDADE = "(0?[1-9]|1[0-2])/\\d{4}";

    private final String numero;
    private final String validade;

    /** @throws BikeshareException número ou validade vazios ou fora do formato */
    public Cartao(String numero, String validade) throws BikeshareException {
        Validador.obrigatorio(numero, NumeroCartaoNuloException::new);
        Validador.formato(numero, FORMATO_NUMERO, NumeroCartaoInvalidoException::new);
        Validador.obrigatorio(validade, ValidadeCartaoNulaException::new);
        Validador.formato(validade, FORMATO_VALIDADE, ValidadeCartaoInvalidaException::new);
        this.numero = numero;
        this.validade = validade;
    }

    @Override
    public String getNome() {
        return "cartao";
    }

    @Override
    protected String getNumeroCartao() {
        return numero;
    }

    @Override
    protected String getValidadeCartao() {
        return validade;
    }
}
