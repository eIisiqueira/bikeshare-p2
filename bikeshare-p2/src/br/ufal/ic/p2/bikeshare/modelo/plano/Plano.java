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
    private final int franquiaMinutos;
    private final BigDecimal valorMinutoExcedente;
    /** {@code null} quando o plano não cobra mensalidade (ex.: avulso). */
    private final BigDecimal mensalidadePadrao;

    /**
     * @throws BikeshareException nome vazio, franquia negativa, valor excedente ausente
     *                            ou negativo, mensalidade negativa
     */
    public Plano(String nome, int franquiaMinutos, BigDecimal valorMinutoExcedente, BigDecimal mensalidadePadrao)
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

    public String getNome() {
        return nome;
    }

    public boolean possuiMensalidade() {
        return mensalidadePadrao != null;
    }

    public BigDecimal getMensalidadePadrao() {
        return mensalidadePadrao;
    }

    /**
     * Calcula o valor de uma corrida.
     *
     * @param minutos            duração da corrida
     * @param adicionalPorMinuto adicional do tipo de bicicleta (zero para convencional);
     *                           é cobrado em todos os minutos, mesmo dentro da franquia
     * @return (minutos além da franquia × valor excedente) + (minutos × adicional)
     */
    public BigDecimal calcularValor(long minutos, BigDecimal adicionalPorMinuto) {
        long excedentes = Math.max(0, minutos - franquiaMinutos);
        BigDecimal tarifa = valorMinutoExcedente.multiply(BigDecimal.valueOf(excedentes));
        BigDecimal adicional = adicionalPorMinuto.multiply(BigDecimal.valueOf(minutos));
        return tarifa.add(adicional);
    }

    /**
     * Interpreta a mensalidade informada ao contratar este plano.
     *
     * @return a mensalidade contratada, ou {@code null} se o plano não tem mensalidade
     * @throws BikeshareException o plano não tem mensalidade e uma foi informada, ou tem e o valor
     *                            está vazio, não é número, tem mais de duas casas ou é negativo
     */
    public BigDecimal lerMensalidadeContratada(String texto) throws BikeshareException {
        if (!possuiMensalidade()) {
            if (!Validador.vazio(texto)) {
                throw new PlanoSemMensalidadeException();
            }
            return null;
        }
        Validador.obrigatorio(texto, MensalidadeNulaException::new);
        BigDecimal valor = Validador.dinheiro(texto, MensalidadeNaoNumericaException::new,
                MensalidadeComCasasDecimaisDemaisException::new);
        validarMensalidade(valor);
        return valor;
    }

    /** Verifica se a mensalidade combina com este plano (só existe se o plano cobra mensalidade). */
    public void validarMensalidadeContratada(BigDecimal mensalidade) throws BikeshareException {
        if (possuiMensalidade() != (mensalidade != null)) {
            throw new PlanoSemMensalidadeException();
        }
        validarMensalidade(mensalidade);
    }
}
