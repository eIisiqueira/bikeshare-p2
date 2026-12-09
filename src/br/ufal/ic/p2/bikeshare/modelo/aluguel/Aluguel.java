package br.ufal.ic.p2.bikeshare.modelo.aluguel;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.DevolucaoAntesDaRetiradaException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.IdAluguelNuloException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.DataNulaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.EstadoBicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.modelo.penalidade.PenalidadeAtraso;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Uma corrida: do momento da retirada até a devolução.
 * O aluguel conhece sua duração e decide como termina (finalizado, cancelado ou expirado).
 */
public class Aluguel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Usuario usuario;
    private final Bicicleta bicicleta;
    private final Estacao estacaoOrigem;
    private final LocalDateTime inicio;
    private LocalDateTime fim;
    private Estacao estacaoDestino;
    private BigDecimal valorCobrado = BigDecimal.ZERO;
    private EstadoAluguel estado = EstadoAluguel.EM_ANDAMENTO;

    /** @throws BikeshareException se algum dado obrigatório da corrida estiver ausente */
    public Aluguel(String id, Usuario usuario, Bicicleta bicicleta, Estacao estacaoOrigem, LocalDateTime inicio)
            throws BikeshareException {
        this.id = Validador.obrigatorio(id, IdAluguelNuloException::new);
        this.usuario = Validador.presente(usuario, UsuarioNaoExisteException::new);
        this.bicicleta = Validador.presente(bicicleta, BicicletaNaoExisteException::new);
        this.estacaoOrigem = Validador.presente(estacaoOrigem, EstacaoNaoExisteException::new);
        this.inicio = Validador.presente(inicio, DataNulaException::new);
    }

    /**
     * Devolve a bicicleta e encerra o aluguel.
     * <ul>
     *   <li>passou do tempo máximo → {@code expirado}: sem tarifa, penalidade automática,
     *       usuário inadimplente e bicicleta em manutenção;</li>
     *   <li>mesma estação dentro da carência → {@code cancelado}, sem cobrança;</li>
     *   <li>senão → {@code finalizado}, valor calculado pelo plano do usuário e cobrado no
     *       método de pagamento.</li>
     * </ul>
     *
     * @throws BikeshareException aluguel não está em andamento, data anterior à retirada,
     *                            estação cheia ou saldo insuficiente
     */
    public void devolver(Estacao destino, LocalDateTime dataFim, Configuracao config) throws BikeshareException {
        validarDevolucao(destino, dataFim);
        long minutos = Duration.between(inicio, dataFim).toMinutes();
        if (minutos > config.getTempoMaximoMinutos()) {
            usuario.receberPenalidade(new PenalidadeAtraso(config.getPenalidadeAtraso()));
            encerrar(destino, dataFim, EstadoAluguel.EXPIRADO, EstadoBicicleta.EM_MANUTENCAO, BigDecimal.ZERO);
        } else if (destino == estacaoOrigem && minutos <= config.getCarenciaMinutos()) {
            encerrar(destino, dataFim, EstadoAluguel.CANCELADO, EstadoBicicleta.DISPONIVEL, BigDecimal.ZERO);
        } else {
            BigDecimal valor = usuario.getPlano().calcularTarifa(minutos)
                    .add(bicicleta.calcularAdicional(minutos, config));
            usuario.cobrar(valor);
            encerrar(destino, dataFim, EstadoAluguel.FINALIZADO, EstadoBicicleta.DISPONIVEL, valor);
        }
    }

    private void validarDevolucao(Estacao destino, LocalDateTime dataFim) throws BikeshareException {
        estado.validarDevolucao();
        if (dataFim.isBefore(inicio)) {
            throw new DevolucaoAntesDaRetiradaException();
        }
        destino.validarVagaParaDevolucao();
    }

    private void encerrar(Estacao destino, LocalDateTime dataFim, EstadoAluguel estadoFinal,
                          EstadoBicicleta estadoBicicleta, BigDecimal valor) throws BikeshareException {
        destino.receberDevolucao(bicicleta, estadoBicicleta);
        usuario.encerrarAluguel(this);
        this.fim = dataFim;
        this.estacaoDestino = destino;
        this.valorCobrado = valor;
        this.estado = estadoFinal;
    }

    /** @throws AluguelEmAndamentoException se a bicicleta ainda não foi devolvida */
    public LocalDateTime getFim() throws AluguelEmAndamentoException {
        return exigirEncerrado().fim;
    }

    /** @throws AluguelEmAndamentoException se a bicicleta ainda não foi devolvida */
    public Estacao getEstacaoDestino() throws AluguelEmAndamentoException {
        return exigirEncerrado().estacaoDestino;
    }

    /** @throws AluguelEmAndamentoException se a bicicleta ainda não foi devolvida */
    public BigDecimal getValorCobrado() throws AluguelEmAndamentoException {
        return exigirEncerrado().valorCobrado;
    }

    /** Dados da devolução só existem depois que o aluguel sai de "em andamento". */
    private Aluguel exigirEncerrado() throws AluguelEmAndamentoException {
        estado.validarDadosDeDevolucao();
        return this;
    }

    /**
     * Valor efetivamente pago por esta corrida: zero enquanto ela está em andamento e nas
     * canceladas e expiradas. Diferente de {@link #getValorCobrado()}, nunca recusa a consulta.
     */
    public BigDecimal getValorPago() {
        return valorCobrado;
    }

    /**
     * Quanto esta corrida faturou no período, contado pelo dia da devolução (quando a cobrança
     * acontece), com os dois extremos incluídos. Corrida ainda não devolvida não faturou nada.
     */
    public BigDecimal faturadoEntre(LocalDate primeiroDia, LocalDate ultimoDia) {
        if (fim == null) {
            return BigDecimal.ZERO;
        }
        LocalDate diaDaDevolucao = fim.toLocalDate();
        boolean noPeriodo = !diaDaDevolucao.isBefore(primeiroDia) && !diaDaDevolucao.isAfter(ultimoDia);
        return noPeriodo ? valorCobrado : BigDecimal.ZERO;
    }

    public String getId() { return id; }
    public EstadoAluguel getEstado() { return estado; }
    public Usuario getUsuario() { return usuario; }
    public Bicicleta getBicicleta() { return bicicleta; }
    public Estacao getEstacaoOrigem() { return estacaoOrigem; }
    public LocalDateTime getInicio() { return inicio; }
}
