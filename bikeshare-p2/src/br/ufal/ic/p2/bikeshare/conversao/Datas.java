package br.ufal.ic.p2.bikeshare.conversao;

import br.ufal.ic.p2.bikeshare.excecao.entrada.DataInvalidaException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.DataNulaException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Ponto único de leitura e escrita de data/hora ("d/M/aaaa H:mm").
 * O sistema nunca usa o relógio real: toda data vem do comando.
 */
public final class Datas {
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("d/M/uuuu H:mm").withResolverStyle(ResolverStyle.STRICT);

    private Datas() {
    }

    /**
     * Lê uma data/hora. Aceita zeros à esquerda ("08:00", "29/02/2024").
     *
     * @throws DataNulaException    se o texto estiver vazio
     * @throws DataInvalidaException se o texto não for uma data válida
     */
    public static LocalDateTime ler(String texto) throws DataNulaException, DataInvalidaException {
        Validador.obrigatorio(texto, DataNulaException::new);
        try {
            return LocalDateTime.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException erro) {
            throw new DataInvalidaException();
        }
    }

    /** Escreve a data/hora sem zeros à esquerda, ex.: {@code 10/3/2025 8:00}. */
    public static String formatar(LocalDateTime data) {
        return data.format(FORMATO);
    }
}
