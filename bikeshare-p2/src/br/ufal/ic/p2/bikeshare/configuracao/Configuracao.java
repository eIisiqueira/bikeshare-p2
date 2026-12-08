package br.ufal.ic.p2.bikeshare.configuracao;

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
        } catch (IOException e) {
            throw new ConfiguracaoInvalidaException(e);
        }
    }

    private void aplicar(Properties p) throws ConfiguracaoInvalidaException {
        try {
            tarifaMinutoAvulso = decimal(p, "tarifaMinutoAvulso", tarifaMinutoAvulso);
            franquiaAssinante = (int) inteiro(p, "franquiaAssinante", franquiaAssinante);
            excedenteAssinante = decimal(p, "excedenteAssinante", excedenteAssinante);
            mensalidadePadraoAssinante = decimal(p, "mensalidadePadraoAssinante", mensalidadePadraoAssinante);
            adicionalMinutoEletrica = decimal(p, "adicionalMinutoEletrica", adicionalMinutoEletrica);
            bateriaMinima = (int) inteiro(p, "bateriaMinima", bateriaMinima);
            carenciaMinutos = inteiro(p, "carenciaMinutos", carenciaMinutos);
            tempoMaximoMinutos = inteiro(p, "tempoMaximoMinutos", tempoMaximoMinutos);
            penalidadeAtraso = decimal(p, "penalidadeAtraso", penalidadeAtraso);
        } catch (NumberFormatException e) {
            throw new ConfiguracaoInvalidaException(e);
        }
    }

    private static BigDecimal decimal(Properties p, String chave, BigDecimal padrao) {
        String valor = p.getProperty(chave);
        BigDecimal numero = valor == null ? padrao : new BigDecimal(valor.trim());
        return exigirNaoNegativo(numero.signum(), numero);
    }

    private static long inteiro(Properties p, String chave, long padrao) {
        String valor = p.getProperty(chave);
        long numero = valor == null ? padrao : Long.parseLong(valor.trim());
        return exigirNaoNegativo(Long.signum(numero), numero);
    }

    private static <T> T exigirNaoNegativo(int sinal, T valor) {
        if (sinal < 0) {
            throw new NumberFormatException("valor negativo");
        }
        return valor;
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
}
