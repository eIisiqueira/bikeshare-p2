package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaJaExisteException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.TipoBicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

/**
 * Casos de uso de estações e bicicletas (US5 a US7): cadastro de estação, entrada e saída
 * de bicicletas e consultas de disponibilidade. Alterações passam pelo {@link ExecutorDeComandos}.
 */
public class ServicoEstacoes {
    private final EstadoSistema estado;
    private final ExecutorDeComandos executor;
    private final Configuracao config;

    public ServicoEstacoes(EstadoSistema estado, ExecutorDeComandos executor, Configuracao config) {
        this.estado = estado;
        this.executor = executor;
        this.config = config;
    }

    /** Cadastra uma estação; a própria estação valida nome, endereço e capacidade. */
    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        return executor.executar(() -> {
            Estacao estacao = new Estacao(estado.novoIdEstacao(), nome, endereco, capacidade);
            estado.adicionar(estacao);
            return estacao.getId();
        });
    }

    /**
     * Cadastra uma bicicleta numa estação. Os dados da bicicleta são validados antes da vaga.
     *
     * @param nivelBateria {@code null} quando o comando não informa bateria
     */
    public void adicionarBicicleta(String idEstacao, String idBicicleta, String tipo, String nivelBateria)
            throws BikeshareException {
        executor.executar(() -> {
            Estacao estacao = estado.buscarEstacao(idEstacao);
            if (estado.existeBicicleta(idBicicleta)) {
                throw new BicicletaJaExisteException();
            }
            Bicicleta bicicleta = TipoBicicleta.criar(tipo, idBicicleta, nivelBateria);
            estacao.cadastrar(bicicleta);
            estado.adicionar(bicicleta);
        });
    }

    /** Remove a bicicleta do sistema; o mesmo id pode ser cadastrado de novo depois. */
    public void removerBicicleta(String idEstacao, String idBicicleta) throws BikeshareException {
        executor.executar(() -> {
            Estacao estacao = estado.buscarEstacao(idEstacao);
            Bicicleta bicicleta = estado.buscarBicicleta(idBicicleta);
            estacao.liberar(bicicleta);
            estado.remover(bicicleta);
        });
    }

    public String getAtributoBicicleta(String idBicicleta, String atributo) throws BikeshareException {
        return estado.buscarBicicleta(idBicicleta).getAtributo(atributo);
    }

    public String getEstadoBicicleta(String idBicicleta) throws BikeshareException {
        return estado.buscarBicicleta(idBicicleta).getEstado().toString();
    }

    public String getBicicletasDisponiveis(String idEstacao) throws BikeshareException {
        return String.valueOf(estado.buscarEstacao(idEstacao).contarDisponiveis(config));
    }

    public String getVagasDisponiveis(String idEstacao) throws BikeshareException {
        return String.valueOf(estado.buscarEstacao(idEstacao).getVagasLivres());
    }
}
