package br.ufal.ic.p2.bikeshare.modelo.pagamento;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.pagamento.MetodoPagamentoInvalidoException;

/**
 * Fábrica dos métodos de pagamento a partir do token do comando (Factory Method com enum).
 * Cada token sabe quantos dados extras espera e como montar o seu objeto; assim a escolha
 * do tipo acontece uma única vez, aqui, sem perguntar o tipo do objeto em outros lugares.
 */
public enum TipoMetodoPagamento {
    CARTAO("cartao", 2) {
        @Override
        MetodoPagamento criar(SaldoPreCarregado saldoPreCarregado, String[] dados) throws BikeshareException {
            return new Cartao(dados[0], dados[1]);
        }
    },
    PIX("pix", 1) {
        @Override
        MetodoPagamento criar(SaldoPreCarregado saldoPreCarregado, String[] dados) throws BikeshareException {
            return new Pix(dados[0]);
        }
    },
    SALDO_PRE_CARREGADO("saldoPreCarregado", 0) {
        @Override
        MetodoPagamento criar(SaldoPreCarregado saldoPreCarregado, String[] dados) {
            return saldoPreCarregado; // reaproveita o saldo que o usuário já tinha
        }
    };

    private final String token;
    private final int quantidadeDeDados;

    TipoMetodoPagamento(String token, int quantidadeDeDados) {
        this.token = token;
        this.quantidadeDeDados = quantidadeDeDados;
    }

    abstract MetodoPagamento criar(SaldoPreCarregado saldoPreCarregado, String[] dados) throws BikeshareException;

    /**
     * Cria o método de pagamento indicado pelo token.
     *
     * @param saldoPreCarregado saldo do usuário, reaproveitado se o token for saldo pré-carregado
     * @param dados    dados extras do comando (cartão: número e validade; pix: chave; saldo: nenhum)
     * @throws BikeshareException token inexistente, quantidade errada de dados ou dados inválidos
     */
    public static MetodoPagamento criar(String token, SaldoPreCarregado saldoPreCarregado, String... dados)
            throws BikeshareException {
        for (TipoMetodoPagamento tipo : values()) {
            if (tipo.token.equals(token) && tipo.quantidadeDeDados == dados.length) {
                return tipo.criar(saldoPreCarregado, dados);
            }
        }
        throw new MetodoPagamentoInvalidoException();
    }
}
