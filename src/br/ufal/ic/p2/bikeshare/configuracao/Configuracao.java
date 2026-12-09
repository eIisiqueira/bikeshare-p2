package br.ufal.ic.p2.bikeshare.configuracao;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.sistema.ConfiguracaoInvalidaException;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Parâmetros de tarifação e limites de negócio (RNF BS04).
 * <p>
 * Inclui também o nome do arquivo onde o estado é salvo entre execuções.
 * <p>
 * Os valores padrão ficam aqui, num único lugar. Qualquer um deles pode ser trocado sem
 * mexer no código, criando o arquivo {@code bikeshare.properties} na pasta onde o sistema
 * roda (as chaves têm o mesmo nome dos campos; ver README).
 */
public class Configuracao {
    public static final Path ARQUIVO_PADRAO = Path.of("bikeshare.properties");

    private BigDecimal tarifaMinutoAvulso = new BigDecimal("0.50");
    private int franquiaAssinante = 60;
    private BigDecimal excedenteAssinante = new BigDecimal("0.30");
    private BigDecimal mensalidadePadraoAssinante = new BigDecimal("30");
    private BigDecimal adicionalMinutoEletrica = new BigDecimal("0.20");
    private int bateriaMinima = 15;
    private long carenciaMinutos = 2;
    private long tempoMaximoMinutos = 24 * 60;
    private BigDecimal penalidadeAtraso = new BigDecimal("10");
    private Path arquivoEstado = Path.of("bikeshare_estado.ser");

    /** Configuração só com os valores padrão. */
    public Configuracao() {
    }

    /**
     * Lê a configuração do arquivo informado; se ele não existir, usa os valores padrão.
     *
     * @throws ConfiguracaoInvalidaException se o arquivo não puder ser lido ou tiver valor inválido
     */
    public static Configuracao carregar(Path arquivo) throws ConfiguracaoInvalidaException {
        Configuracao config = new Configuracao();
        if (Files.exists(arquivo)) {
            config.aplicar(ler(arquivo));
        }
        return config;
    }

    private static Properties ler(Path arquivo) throws ConfiguracaoInvalidaException {
        Properties propriedades = new Properties();
        try (Reader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            propriedades.load(leitor);
            return propriedades;
        } catch (IOException erro) {
            throw new ConfiguracaoInvalidaException(erro);
        }
    }

    private void aplicar(Properties propriedades) throws ConfiguracaoInvalidaException {
        tarifaMinutoAvulso = decimal(propriedades, "tarifaMinutoAvulso", tarifaMinutoAvulso);
        franquiaAssinante = inteiro(propriedades, "franquiaAssinante", franquiaAssinante);
        excedenteAssinante = decimal(propriedades, "excedenteAssinante", excedenteAssinante);
        mensalidadePadraoAssinante = decimal(propriedades, "mensalidadePadraoAssinante", mensalidadePadraoAssinante);
        adicionalMinutoEletrica = decimal(propriedades, "adicionalMinutoEletrica", adicionalMinutoEletrica);
        bateriaMinima = inteiro(propriedades, "bateriaMinima", bateriaMinima);
        carenciaMinutos = inteiro(propriedades, "carenciaMinutos", (int) carenciaMinutos);
        tempoMaximoMinutos = inteiro(propriedades, "tempoMaximoMinutos", (int) tempoMaximoMinutos);
        penalidadeAtraso = decimal(propriedades, "penalidadeAtraso", penalidadeAtraso);
        arquivoEstado = caminho(propriedades, "arquivoEstado", arquivoEstado);
    }

    /** Caminho de arquivo da chave, ou o padrão se a chave não existir. Vazio não é aceito. */
    private static Path caminho(Properties propriedades, String chave, Path padrao)
            throws ConfiguracaoInvalidaException {
        String valor = propriedades.getProperty(chave);
        if (valor == null) {
            return padrao;
        }
        return Path.of(Validador.obrigatorio(valor, ConfiguracaoInvalidaException::new).trim());
    }

    /** Valor decimal não negativo da chave, ou o padrão se a chave não existir. */
    private static BigDecimal decimal(Properties propriedades, String chave, BigDecimal padrao)
            throws ConfiguracaoInvalidaException {
        String valor = propriedades.getProperty(chave);
        if (valor == null) {
            return padrao;
        }
        BigDecimal numero = Validador.decimal(valor, ConfiguracaoInvalidaException::new);
        recusarSeNegativo(numero.signum() < 0);
        return numero;
    }

    /** Valor inteiro não negativo da chave, ou o padrão se a chave não existir. */
    private static int inteiro(Properties propriedades, String chave, int padrao) throws ConfiguracaoInvalidaException {
        String valor = propriedades.getProperty(chave);
        if (valor == null) {
            return padrao;
        }
        int numero = Validador.inteiro(valor, ConfiguracaoInvalidaException::new);
        recusarSeNegativo(numero < 0);
        return numero;
    }

    private static void recusarSeNegativo(boolean negativo) throws ConfiguracaoInvalidaException {
        if (negativo) {
            throw new ConfiguracaoInvalidaException();
        }
    }

    public BigDecimal getTarifaMinutoAvulso() { return tarifaMinutoAvulso; }
    public int getFranquiaAssinante() { return franquiaAssinante; }
    public BigDecimal getExcedenteAssinante() { return excedenteAssinante; }
    public BigDecimal getMensalidadePadraoAssinante() { return mensalidadePadraoAssinante; }
    public BigDecimal getAdicionalMinutoEletrica() { return adicionalMinutoEletrica; }
    public int getBateriaMinima() { return bateriaMinima; }
    public long getCarenciaMinutos() { return carenciaMinutos; }
    public long getTempoMaximoMinutos() { return tempoMaximoMinutos; }
    public BigDecimal getPenalidadeAtraso() { return penalidadeAtraso; }
    public Path getArquivoEstado() { return arquivoEstado; }
}
