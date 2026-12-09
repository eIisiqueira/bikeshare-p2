package br.ufal.ic.p2.bikeshare.conversao;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorComCasasDecimaisDemaisException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNaoNumericoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.ValorNuloException;

import java.math.BigDecimal;
import java.util.function.Supplier;

/**
 * Validações e conversões de texto reaproveitadas por todo o sistema.
 * <p>
 * Quem chama informa qual exceção lançar (ex.: {@code NomeNuloException::new}), então cada
 * campo continua com o seu erro específico e a regra fica escrita uma única vez.
 */
public final class Validador {
    private static final int CASAS_DECIMAIS_DINHEIRO = 2;

    private Validador() {
    }

    /** Verdadeiro se o texto é nulo, vazio ou só tem espaços. */
    public static boolean vazio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    /** Devolve o próprio texto, ou lança o erro informado se ele estiver vazio. */
    public static <E extends BikeshareException> String obrigatorio(String valor, Supplier<E> seVazio) throws E {
        if (vazio(valor)) {
            throw seVazio.get();
        }
        return valor;
    }

    /**
     * Confere o formato de um texto (já não vazio) com a expressão regular, ignorando espaços
     * nas pontas.
     *
     * @return o texto sem os espaços das pontas, que é o valor a ser guardado
     */
    public static <E extends BikeshareException> String formato(String valor, String regex, Supplier<E> seInvalido)
            throws E {
        String limpo = valor.trim();
        if (!limpo.matches(regex)) {
            throw seInvalido.get();
        }
        return limpo;
    }

    /** Converte para inteiro (só dígitos, sem decimais). */
    public static <E extends BikeshareException> int inteiro(String valor, Supplier<E> seInvalido) throws E {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException erro) {
            throw seInvalido.get();
        }
    }

    /** Converte um decimal no formato brasileiro ("25,5") ou com ponto ("25.5"). */
    public static <E extends BikeshareException> BigDecimal decimal(String valor, Supplier<E> seInvalido) throws E {
        try {
            return new BigDecimal(valor.trim().replace(',', '.'));
        } catch (NumberFormatException erro) {
            throw seInvalido.get();
        }
    }

    /**
     * Converte um valor em dinheiro: decimal com no máximo duas casas
     * (ex.: "0,001" é recusado em vez de virar "0,00").
     */
    public static <E extends BikeshareException, C extends BikeshareException> BigDecimal dinheiro(
            String valor, Supplier<E> seNaoNumerico, Supplier<C> seCasasDemais) throws E, C {
        BigDecimal numero = decimal(valor, seNaoNumerico);
        if (numero.stripTrailingZeros().scale() > CASAS_DECIMAIS_DINHEIRO) {
            throw seCasasDemais.get();
        }
        return numero;
    }

    /**
     * Lê o campo {@code valor} de um comando como dinheiro (recarga de saldo, penalidade):
     * obrigatório, numérico e com no máximo duas casas. Se ele precisa ser positivo, quem
     * recebe o valor é que confere.
     */
    public static BigDecimal valorEmDinheiro(String texto) throws BikeshareException {
        obrigatorio(texto, ValorNuloException::new);
        return dinheiro(texto, ValorNaoNumericoException::new, ValorComCasasDecimaisDemaisException::new);
    }

    /** Lança o erro informado se o objeto for nulo; senão devolve o próprio objeto. */
    public static <T, E extends BikeshareException> T presente(T objeto, Supplier<E> seNulo) throws E {
        if (objeto == null) {
            throw seNulo.get();
        }
        return objeto;
    }
}
