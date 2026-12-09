package br.ufal.ic.p2.bikeshare.conversao;

import br.ufal.ic.p2.bikeshare.excecao.entrada.DataInvalidaException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.DataNulaException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.function.Function;

/**
 * Ponto único de leitura e escrita de datas: data/hora ("d/M/aaaa H:mm") nos aluguéis e
 * só o dia ("d/M/aaaa") nos relatórios.
 * O sistema nunca usa o relógio real: toda data vem do comando.
 */
public final class Datas {
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("d/M/uuuu H:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_DIA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Datas() {
    }

    /**
     * Lê uma data/hora. Aceita zeros à esquerda ("08:00", "29/02/2024").
     *
     * @throws DataNulaException    se o texto estiver vazio
     * @throws DataInvalidaException se o texto não for uma data válida
     */
    public static LocalDateTime ler(String texto) throws DataNulaException, DataInvalidaException {
        return interpretar(texto, valor -> LocalDateTime.parse(valor, FORMATO));
    }

    /**
     * Lê só o dia, sem horário ("1/1/2026 08:00" é recusado). Datas impossíveis, como 31/2, também.
     *
     * @throws DataNulaException    se o texto estiver vazio
     * @throws DataInvalidaException se o texto não for um dia válido
     */
    public static LocalDate lerDia(String texto) throws DataNulaException, DataInvalidaException {
        return interpretar(texto, valor -> LocalDate.parse(valor, FORMATO_DIA));
    }

    /** Leitura comum aos dois formatos: texto obrigatório e erro único para formato inválido. */
    private static <T> T interpretar(String texto, Function<String, T> conversao)
            throws DataNulaException, DataInvalidaException {
        Validador.obrigatorio(texto, DataNulaException::new);
        try {
            return conversao.apply(texto.trim());
        } catch (DateTimeParseException erro) {
            throw new DataInvalidaException();
        }
    }

    /** Escreve a data/hora sem zeros à esquerda, ex.: {@code 10/3/2025 8:00}. */
    public static String formatar(LocalDateTime data) {
        return data.format(FORMATO);
    }
}
