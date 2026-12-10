import easyaccept.EasyAccept;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Roda os testes de aceitação da pasta {@code tests}, em ordem: us1, us1_1, us2, ...
 * <p>
 * A lista não é escrita à mão: os arquivos são descobertos na pasta. Por padrão rodam só
 * as US já entregues ({@link #ULTIMA_US_PADRAO}); outra US final pode ser passada como
 * argumento (ex.: {@code java ... Main 16} roda todas).
 */
public class Main {
    private static final String FACADE = "br.ufal.ic.p2.bikeshare.Facade";
    private static final Path PASTA_TESTES = Path.of("tests");
    /** Última US do milestone atual (milestone 2: todas, US1 a US16). */
    private static final int ULTIMA_US_PADRAO = 16;
    /** Nome dos scripts: {@code usN.txt} ou, para os testes de persistência, {@code usN_1.txt}. */
    private static final Pattern NOME_TESTE = Pattern.compile("us(\\d+)(_\\d+)?\\.txt");
    private static final int NAO_E_TESTE = -1;

    public static void main(String[] args) throws IOException {
        int ultimaUs = args.length > 0 ? Integer.parseInt(args[0]) : ULTIMA_US_PADRAO;
        for (Path teste : listarTestes(ultimaUs)) {
            EasyAccept.main(new String[]{FACADE, teste.toString()});
        }
    }

    /** Scripts de teste da US1 até {@code ultimaUs}, ordenados pelo número da US. */
    private static List<Path> listarTestes(int ultimaUs) throws IOException {
        try (Stream<Path> arquivos = Files.list(PASTA_TESTES)) {
            return arquivos
                    .filter(arquivo -> numeroDaUs(arquivo) != NAO_E_TESTE && numeroDaUs(arquivo) <= ultimaUs)
                    .sorted(Comparator.comparingInt(Main::numeroDaUs).thenComparing(Path::toString))
                    .toList();
        }
    }

    /** Número da US no nome do arquivo, ou {@link #NAO_E_TESTE} se não for um script de teste. */
    private static int numeroDaUs(Path arquivo) {
        Matcher nome = NOME_TESTE.matcher(arquivo.getFileName().toString());
        return nome.matches() ? Integer.parseInt(nome.group(1)) : NAO_E_TESTE;
    }
}
