package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaSemBateriaException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.NivelBateriaNaoNumericoException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.NivelBateriaNuloException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.TipoInvalidoException;

/**
 * Fábrica de bicicletas a partir do token do comando (Factory Method com enum).
 * Único ponto do sistema que "conhece" os tipos concretos.
 */
public enum TipoBicicleta {
    CONVENCIONAL("convencional") {
        @Override
        Bicicleta criar(String id, String nivelBateria) throws BikeshareException {
            if (nivelBateria != null) {
                throw new BicicletaSemBateriaException();
            }
            return new BicicletaConvencional(id);
        }
    },
    ELETRICA("eletrica") {
        @Override
        Bicicleta criar(String id, String nivelBateria) throws BikeshareException {
            Validador.obrigatorio(nivelBateria, NivelBateriaNuloException::new);
            int nivel = Validador.inteiro(nivelBateria, NivelBateriaNaoNumericoException::new);
            return new BicicletaEletrica(id, nivel);
        }
    };

    private final String token;

    TipoBicicleta(String token) {
        this.token = token;
    }

    abstract Bicicleta criar(String id, String nivelBateria) throws BikeshareException;

    /**
     * Cria a bicicleta do tipo indicado; a própria bicicleta valida os seus dados.
     *
     * @param nivelBateria {@code null} quando o comando não informou bateria
     * @throws BikeshareException tipo inválido, id vazio ou bateria inválida/indevida
     */
    public static Bicicleta criar(String token, String id, String nivelBateria) throws BikeshareException {
        for (TipoBicicleta tipo : values()) {
            if (tipo.token.equals(token)) {
                return tipo.criar(id, nivelBateria);
            }
        }
        throw new TipoInvalidoException();
    }
}
