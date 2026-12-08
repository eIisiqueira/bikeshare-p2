package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorComCasasDecimaisDemaisException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNaoNumericoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNaoPositivoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNuloException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.SaldoInsuficienteException;

import java.math.BigDecimal;

/**
 * Carteira de saldo pré-carregado. O usuário recarrega; cada corrida é debitada na devolução.
 * Sem saldo positivo não é possível retirar, e uma cobrança maior que o saldo é recusada.
 * O saldo nunca fica negativo.
 */
public class SaldoPreCarregado extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private BigDecimal saldo = BigDecimal.ZERO;

    @Override
    public String getNome() {
        return "saldoPreCarregado";
    }

    @Override
    protected BigDecimal getSaldo() {
        return saldo;
    }

    /** @throws BikeshareException valor vazio, não numérico, com mais de duas casas ou não positivo */
    @Override
    public void recarregar(String texto) throws BikeshareException {
        Validador.obrigatorio(texto, ValorNuloException::new);
        BigDecimal valor = Validador.dinheiro(texto, ValorNaoNumericoException::new,
                ValorComCasasDecimaisDemaisException::new);
        if (valor.signum() <= 0) {
            throw new ValorNaoPositivoException();
        }
        saldo = saldo.add(valor);
    }

    @Override
    public void validarRetirada() throws SaldoInsuficienteException {
        if (saldo.signum() <= 0) {
            throw new SaldoInsuficienteException();
        }
    }

    /** @throws BikeshareException valor negativo ou maior que o saldo */
    @Override
    public void cobrar(BigDecimal valor) throws BikeshareException {
        if (valor.signum() < 0) {
            throw new ValorNaoPositivoException();
        }
        if (saldo.compareTo(valor) < 0) {
            throw new SaldoInsuficienteException();
        }
        saldo = saldo.subtract(valor);
    }
}
