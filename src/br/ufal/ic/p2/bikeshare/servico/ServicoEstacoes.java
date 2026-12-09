package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaJaExisteException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.TipoBicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioBicicletas;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioEstacoes;
import br.ufal.ic.p2.bikeshare.servico.atributo.AtributosBicicleta;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

/**
 * Casos de uso de estações e bicicletas (US5 a US7): cadastro de estação, entrada e saída
 * de bicicletas e consultas de disponibilidade. Alterações passam pelo {@link ExecutorDeComandos}.
 */
public class ServicoEstacoes {
    private final RepositorioEstacoes estacoes;
    private final RepositorioBicicletas bicicletas;
    private final ExecutorDeComandos executor;
    private final Configuracao config;

    public ServicoEstacoes(EstadoSistema estado, ExecutorDeComandos executor, Configuracao config) {
        this.estacoes = estado.getEstacoes();
        this.bicicletas = estado.getBicicletas();
        this.executor = executor;
        this.config = config;
    }

    /** Cadastra uma estação; a própria estação valida nome, endereço e capacidade. */
    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        return executor.executar(() -> {
            Estacao estacao = new Estacao(estacoes.novoId(), nome, endereco, capacidade);
            estacoes.adicionar(estacao);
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
            Estacao estacao = estacoes.buscar(idEstacao);
            if (bicicletas.existe(idBicicleta)) {
                throw new BicicletaJaExisteException();
            }
            Bicicleta bicicleta = TipoBicicleta.criar(tipo, idBicicleta, nivelBateria);
            estacao.cadastrar(bicicleta);
            bicicletas.adicionar(bicicleta);
        });
    }

    /** Remove a bicicleta do sistema; o mesmo id pode ser cadastrado de novo depois. */
    public void removerBicicleta(String idEstacao, String idBicicleta) throws BikeshareException {
        executor.executar(() -> {
            Estacao estacao = estacoes.buscar(idEstacao);
            Bicicleta bicicleta = bicicletas.buscar(idBicicleta);
            estacao.remover(bicicleta);
            bicicletas.remover(bicicleta);
        });
    }

    /** Registra um defeito na bicicleta, que vai para manutenção (US14). */
    public void lancarDefeito(String idBicicleta, String descricao) throws BikeshareException {
        executor.executar(() -> bicicletas.buscar(idBicicleta).lancarDefeito(descricao));
    }

    /** Conclui a manutenção da bicicleta, que volta a ficar disponível (US14). */
    public void concluirManutencao(String idBicicleta) throws BikeshareException {
        executor.executar(() -> bicicletas.buscar(idBicicleta).concluirManutencao());
    }

    public String getAtributoBicicleta(String idBicicleta, String atributo) throws BikeshareException {
        return AtributosBicicleta.ler(bicicletas.buscar(idBicicleta), atributo);
    }

    public String getEstadoBicicleta(String idBicicleta) throws BikeshareException {
        return bicicletas.buscar(idBicicleta).getEstado().toString();
    }

    public String getBicicletasDisponiveis(String idEstacao) throws BikeshareException {
        return String.valueOf(estacoes.buscar(idEstacao).contarDisponiveis(config));
    }

    public String getVagasDisponiveis(String idEstacao) throws BikeshareException {
        return String.valueOf(estacoes.buscar(idEstacao).getVagasLivres());
    }
}
