package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaIndisponivelException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaJaEstacionadaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaSemBateriaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.IdBicicletaNuloException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.AtributoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;

import java.io.Serializable;
import java.math.BigDecimal;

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

    protected Bicicleta(String id) throws IdBicicletaNuloException {
        this.id = Validador.obrigatorio(id, IdBicicletaNuloException::new);
    }

    /** Token do tipo: {@code convencional} ou {@code eletrica}. */
    public abstract String getTipo();

    public String getNivelBateria() throws BicicletaSemBateriaException {
        throw new BicicletaSemBateriaException();
    }

    /** Valor extra cobrado por minuto de uso. Convencional: zero. */
    public BigDecimal adicionalPorMinuto(Configuracao config) {
        return BigDecimal.ZERO;
    }

    /** Se a bicicleta entra na contagem de "disponíveis" da estação. */
    public boolean estaDisponivel(Configuracao config) {
        return estado == EstadoBicicleta.DISPONIVEL;
    }

    /** @throws BikeshareException se a bicicleta não puder ser retirada agora */
    public void validarRetirada(Configuracao config) throws BikeshareException {
        if (estado != EstadoBicicleta.DISPONIVEL) {
            throw new BicicletaIndisponivelException();
        }
    }

    public String getAtributo(String atributo) throws BikeshareException {
        return switch (atributo) {
            case "tipo" -> getTipo();
            case "estado" -> estado.toString();
            case "estacao" -> estacao == null ? "nenhuma" : estacao.getId();
            case "nivelBateria" -> getNivelBateria();
            default -> throw new AtributoNaoExisteException();
        };
    }

    /** Sai da estação e passa a estar em uso. Só uma bicicleta disponível pode sair. */
    public void retirar() throws BicicletaIndisponivelException {
        if (estado != EstadoBicicleta.DISPONIVEL) {
            throw new BicicletaIndisponivelException();
        }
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

    public String getId() { return id; }
    public EstadoBicicleta getEstado() { return estado; }
}
