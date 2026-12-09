package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaIndisponivelException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaJaEstacionadaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaSemBateriaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.DescricaoNulaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.IdBicicletaNuloException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Bicicleta compartilhada. A base define o comportamento da bicicleta convencional;
 * {@link BicicletaEletrica} sobrescreve só o que muda (bateria e adicional por minuto).
 * Assim retirada, devolução e contagem de disponíveis tratam qualquer bicicleta do mesmo jeito.
 * <p>
 * As mudanças de estado seguem o diagrama do PDF: só sai da estação quem está disponível,
 * e só entra numa estação quem não está em nenhuma.
 */
public abstract class Bicicleta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private EstadoBicicleta estado = EstadoBicicleta.DISPONIVEL;
    /** Estação onde está; {@code null} enquanto está em uso ou antes do cadastro. */
    private Estacao estacao;
    /** Defeito relatado que levou a bicicleta à manutenção; {@code null} se não há defeito aberto. */
    private String defeito;

    protected Bicicleta(String id) throws IdBicicletaNuloException {
        this.id = Validador.obrigatorio(id, IdBicicletaNuloException::new);
    }

    /** Token do tipo: {@code convencional} ou {@code eletrica}. */
    public abstract String getTipo();

    /** @throws BicicletaSemBateriaException se a bicicleta não for elétrica */
    public int getNivelBateria() throws BicicletaSemBateriaException {
        throw new BicicletaSemBateriaException();
    }

    /**
     * Valor extra que o tipo de bicicleta cobra por uma corrida, somado à tarifa do plano.
     * Convencional: nada.
     */
    public BigDecimal calcularAdicional(long minutos, Configuracao config) {
        return BigDecimal.ZERO;
    }

    /** Se a bicicleta entra na contagem de "disponíveis" da estação. */
    public boolean estaDisponivel(Configuracao config) {
        return estado.permiteRetirada();
    }

    /** @throws BikeshareException se a bicicleta não puder ser retirada agora */
    public void validarRetirada(Configuracao config) throws BikeshareException {
        estado.validarDisponivel();
    }

    /** @throws BicicletaIndisponivelException se a bicicleta não está disponível (em uso ou em manutenção) */
    public void validarRemocao() throws BicicletaIndisponivelException {
        estado.validarDisponivel();
    }

    /**
     * Registra um defeito e manda a bicicleta para manutenção (US14). Ela continua ocupando
     * a vaga na estação, mas deixa de contar como disponível.
     *
     * @throws BikeshareException descrição vazia, bicicleta em uso ou já em manutenção
     */
    public void lancarDefeito(String descricao) throws BikeshareException {
        Validador.obrigatorio(descricao, DescricaoNulaException::new);
        estado = estado.lancarDefeito();
        defeito = descricao;
    }

    /** Conclui a manutenção: a bicicleta volta a ficar disponível e o defeito é encerrado. */
    public void concluirManutencao() throws BikeshareException {
        estado = estado.concluirManutencao();
        defeito = null;
    }

    /** Defeito em aberto, se houver. */
    public Optional<String> getDefeito() {
        return Optional.ofNullable(defeito);
    }

    /** Sai da estação e passa a estar em uso. Só uma bicicleta disponível pode sair. */
    public void retirar() throws BicicletaIndisponivelException {
        estado.validarDisponivel();
        estado = EstadoBicicleta.EM_USO;
        estacao = null;
    }

    /**
     * Entra numa estação (cadastro ou devolução) já com o novo estado.
     *
     * @throws BikeshareException se já estiver em alguma estação ou se os dados forem nulos
     */
    public void estacionar(Estacao destino, EstadoBicicleta novoEstado) throws BikeshareException {
        if (estacao != null) {
            throw new BicicletaJaEstacionadaException();
        }
        estacao = Validador.presente(destino, EstacaoNaoExisteException::new);
        estado = Validador.presente(novoEstado, BicicletaIndisponivelException::new);
    }

    /** Estação onde a bicicleta está; vazio enquanto está em uso. */
    public Optional<Estacao> getEstacao() {
        return Optional.ofNullable(estacao);
    }

    public String getId() { return id; }
    public EstadoBicicleta getEstado() { return estado; }
}
