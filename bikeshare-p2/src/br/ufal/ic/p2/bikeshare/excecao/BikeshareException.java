package br.ufal.ic.p2.bikeshare.excecao;

/**
 * Base de todas as exceções de negócio do BIKESHARE.
 * <p>
 * Cada situação de erro tem a sua própria subclasse, com a mensagem fixa definida nela,
 * organizada em subpacotes por assunto (usuario, estacao, bicicleta, aluguel, plano,
 * pagamento, entrada, sistema). Assim a mesma situação gera sempre a mesma exceção e o
 * mesmo texto em qualquer comando (RNF BS05).
 */
public abstract class BikeshareException extends Exception {
    private static final long serialVersionUID = 1L;

    protected BikeshareException(String mensagem) {
        super(mensagem);
    }

    protected BikeshareException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
