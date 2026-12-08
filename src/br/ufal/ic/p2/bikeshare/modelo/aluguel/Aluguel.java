package br.ufal.ic.p2.bikeshare.modelo.aluguel;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Datas;
import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoEmAndamentoException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.DevolucaoAntesDaRetiradaException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.IdAluguelNuloException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.DataNulaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.EstadoBicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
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
     *   <li>senão → {@code finalizado}, valor calculado pelo plano do usuário e cobrado no método de pagamento.</li>
     * </ul>
     *
     * @throws BikeshareException aluguel não está em andamento, data anterior à retirada,
     *                            estação cheia ou saldo insuficiente
     */
    public void devolver(Estacao destino, LocalDateTime dataFim, Configuracao config) throws BikeshareException {
        validarDevolucao(destino, dataFim);
        long minutos = Duration.between(inicio, dataFim).toMinutes();
        if (minutos > config.getTempoMaximoMinutos()) {
            usuario.aplicarPenalidade(config.getPenalidadeAtraso());
            encerrar(destino, dataFim, EstadoAluguel.EXPIRADO, EstadoBicicleta.EM_MANUTENCAO, BigDecimal.ZERO);
        } else if (destino == estacaoOrigem && minutos <= config.getCarenciaMinutos()) {
            encerrar(destino, dataFim, EstadoAluguel.CANCELADO, EstadoBicicleta.DISPONIVEL, BigDecimal.ZERO);
        } else {
            BigDecimal valor = usuario.getPlano().calcularValor(minutos, bicicleta.adicionalPorMinuto(config));
            usuario.cobrar(valor);
            encerrar(destino, dataFim, EstadoAluguel.FINALIZADO, EstadoBicicleta.DISPONIVEL, valor);
        }
    }

    private void validarDevolucao(Estacao destino, LocalDateTime dataFim) throws BikeshareException {
        if (estado != EstadoAluguel.EM_ANDAMENTO) {
            throw new AluguelNaoEmAndamentoException();
        }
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

    /**
     * Devolve um atributo formatado. Dados de devolução (fim, destino, valor) só existem
     * depois que o aluguel sai de "em andamento".
     */
    public String getAtributo(String atributo) throws BikeshareException {
        return switch (atributo) {
            case "estado" -> estado.toString();
            case "usuario" -> usuario.getId();
            case "bicicleta" -> bicicleta.getId();
            case "estacaoOrigem" -> estacaoOrigem.getId();
            case "inicio" -> Datas.formatar(inicio);
            case "fim" -> Datas.formatar(exigirEncerrado().fim);
            case "estacaoDestino" -> exigirEncerrado().estacaoDestino.getId();
            case "valorCobrado" -> Formatador.dinheiro(exigirEncerrado().valorCobrado);
            default -> throw new AtributoNaoExisteException();
        };
    }

    private Aluguel exigirEncerrado() throws AluguelEmAndamentoException {
        if (estado == EstadoAluguel.EM_ANDAMENTO) {
            throw new AluguelEmAndamentoException();
        }
        return this;
    }

    public String getId() { return id; }
    public EstadoAluguel getEstado() { return estado; }
    public BigDecimal getValorCobrado() { return valorCobrado; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
}
