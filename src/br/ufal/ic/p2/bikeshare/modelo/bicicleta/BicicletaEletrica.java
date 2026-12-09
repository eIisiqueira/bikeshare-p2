package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.NivelBateriaForaDoIntervaloException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.NivelBateriaInsuficienteException;

import java.math.BigDecimal;

/**
 * Bicicleta elétrica: tem nível de bateria (0 a 100), cobra adicional por minuto e só pode
 * ser retirada (e só conta como disponível) com bateria no mínimo configurado.
 */
public class BicicletaEletrica extends Bicicleta {
    private static final long serialVersionUID = 1L;
    private static final int BATERIA_MINIMA_POSSIVEL = 0;
    private static final int BATERIA_MAXIMA_POSSIVEL = 100;

    private final int nivelBateria;

    /** @throws BikeshareException id vazio ou bateria fora de 0 a 100 */
    public BicicletaEletrica(String id, int nivelBateria) throws BikeshareException {
        super(id);
        if (nivelBateria < BATERIA_MINIMA_POSSIVEL || nivelBateria > BATERIA_MAXIMA_POSSIVEL) {
            throw new NivelBateriaForaDoIntervaloException();
        }
        this.nivelBateria = nivelBateria;
    }

    @Override
    public String getTipo() {
        return "eletrica";
    }

    @Override
    public int getNivelBateria() {
        return nivelBateria;
    }

    /** Adicional da elétrica: cobrado em todos os minutos, mesmo dentro da franquia do plano. */
    @Override
    public BigDecimal calcularAdicional(long minutos, Configuracao config) {
        return config.getAdicionalMinutoEletrica().multiply(BigDecimal.valueOf(minutos));
    }

    @Override
    public boolean estaDisponivel(Configuracao config) {
        return super.estaDisponivel(config) && temBateriaSuficiente(config);
    }

    @Override
    public void validarRetirada(Configuracao config) throws BikeshareException {
        super.validarRetirada(config);
        if (!temBateriaSuficiente(config)) {
            throw new NivelBateriaInsuficienteException();
        }
    }

    private boolean temBateriaSuficiente(Configuracao config) {
        return nivelBateria >= config.getBateriaMinima();
    }
}
