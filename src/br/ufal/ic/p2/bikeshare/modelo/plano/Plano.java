package br.ufal.ic.p2.bikeshare.modelo.plano;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.plano.FranquiaNegativaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeComCasasDecimaisDemaisException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeNaoNumericaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeNegativaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeNulaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.NomePlanoNuloException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoSemMensalidadeException;
import br.ufal.ic.p2.bikeshare.excecao.plano.ValorMinutoExcedenteNegativoException;
import br.ufal.ic.p2.bikeshare.excecao.plano.ValorMinutoExcedenteNuloException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Modalidade de tarifação: franquia de minutos grátis por corrida + valor por minuto excedente,
 * com ou sem mensalidade.
 * <p>
 * Todos os planos seguem a mesma fórmula, então cada plano é um <b>objeto configurado</b>,
 * não uma subclasse. O avulso é "franquia 0, sem mensalidade"; o assinante tem franquia e
 * mensalidade. Planos criados em tempo de execução (US12) entram como novos objetos.
 */
public class Plano implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nome;
    private int franquiaMinutos;
    private BigDecimal valorMinutoExcedente;
    /** {@code null} quando o plano não cobra mensalidade (ex.: avulso); nunca sai daqui como null. */
    private BigDecimal mensalidadePadrao;

    /**
     * Plano sem mensalidade, como o avulso.
     *
     * @throws BikeshareException nome vazio, franquia negativa, valor excedente ausente ou negativo
     */
    public static Plano semMensalidade(String nome, int franquiaMinutos, BigDecimal valorMinutoExcedente)
            throws BikeshareException {
        return new Plano(nome, franquiaMinutos, valorMinutoExcedente, null);
    }

    /**
     * Plano com mensalidade, como o assinante.
     *
     * @throws BikeshareException os erros de {@link #semMensalidade}, ou mensalidade ausente ou negativa
     */
    public static Plano comMensalidade(String nome, int franquiaMinutos, BigDecimal valorMinutoExcedente,
                                       BigDecimal mensalidadePadrao) throws BikeshareException {
        Validador.presente(mensalidadePadrao, MensalidadeNulaException::new);
        return new Plano(nome, franquiaMinutos, valorMinutoExcedente, mensalidadePadrao);
    }

    private Plano(String nome, int franquiaMinutos, BigDecimal valorMinutoExcedente, BigDecimal mensalidadePadrao)
            throws BikeshareException {
        this.nome = Validador.obrigatorio(nome, NomePlanoNuloException::new);
        if (franquiaMinutos < 0) {
            throw new FranquiaNegativaException();
        }
        Validador.presente(valorMinutoExcedente, ValorMinutoExcedenteNuloException::new);
        if (valorMinutoExcedente.signum() < 0) {
            throw new ValorMinutoExcedenteNegativoException();
        }
        validarMensalidade(mensalidadePadrao);
        this.franquiaMinutos = franquiaMinutos;
        this.valorMinutoExcedente = valorMinutoExcedente;
        this.mensalidadePadrao = mensalidadePadrao;
    }

    private static void validarMensalidade(BigDecimal mensalidade) throws MensalidadeNegativaException {
        if (mensalidade != null && mensalidade.signum() < 0) {
            throw new MensalidadeNegativaException();
        }
    }

    /**
     * Passa a cobrar como outro plano já validado (franquia, minuto excedente e mensalidade
     * padrão). Usado para aplicar a configuração atual aos planos padrão salvos.
     */
    public void reajustarPara(Plano novasTarifas) {
        this.franquiaMinutos = novasTarifas.franquiaMinutos;
        this.valorMinutoExcedente = novasTarifas.valorMinutoExcedente;
        this.mensalidadePadrao = novasTarifas.mensalidadePadrao;
    }

    public String getNome() {
        return nome;
    }

    public boolean possuiMensalidade() {
        return mensalidadePadrao != null;
    }

    /** Mensalidade cobrada de quem contrata o plano sem informar outra; vazia se o plano não tem mensalidade. */
    public Optional<BigDecimal> getMensalidadePadrao() {
        return Optional.ofNullable(mensalidadePadrao);
    }

    /**
     * Tarifa do plano para uma corrida: só os minutos além da franquia são cobrados.
     * Adicionais que dependem da bicicleta são calculados pela própria bicicleta.
     *
     * @param minutos duração da corrida
     * @return minutos além da franquia × valor do minuto excedente
     */
    public BigDecimal calcularTarifa(long minutos) {
        long excedentes = Math.max(0, minutos - franquiaMinutos);
        return valorMinutoExcedente.multiply(BigDecimal.valueOf(excedentes));
    }

    /**
     * Interpreta a mensalidade informada ao contratar este plano.
     *
     * @return a mensalidade contratada; vazia se o plano não tem mensalidade
     * @throws BikeshareException o plano não tem mensalidade e uma foi informada, ou tem e o valor
     *                            está vazio, não é número, tem mais de duas casas ou é negativo
     */
    public Optional<BigDecimal> lerMensalidadeContratada(String texto) throws BikeshareException {
        if (!possuiMensalidade()) {
            if (!Validador.vazio(texto)) {
                throw new PlanoSemMensalidadeException();
            }
            return Optional.empty();
        }
        Validador.obrigatorio(texto, MensalidadeNulaException::new);
        BigDecimal valor = Validador.dinheiro(texto, MensalidadeNaoNumericaException::new,
                MensalidadeComCasasDecimaisDemaisException::new);
        validarMensalidade(valor);
        return Optional.of(valor);
    }

    /** Verifica se a mensalidade combina com este plano (só existe se o plano cobra mensalidade). */
    public void validarMensalidadeContratada(BigDecimal mensalidade) throws BikeshareException {
        if (possuiMensalidade() != (mensalidade != null)) {
            throw new PlanoSemMensalidadeException();
        }
        validarMensalidade(mensalidade);
    }
}
