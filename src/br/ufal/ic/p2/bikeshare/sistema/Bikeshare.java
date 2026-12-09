package br.ufal.ic.p2.bikeshare.sistema;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.repositorio.Persistencia;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.servico.ServicoAlugueis;
import br.ufal.ic.p2.bikeshare.servico.ServicoPlanos;
import br.ufal.ic.p2.bikeshare.servico.ServicoEstacoes;
import br.ufal.ic.p2.bikeshare.servico.ServicoUsuarios;

/**
 * Monta e controla o ciclo de vida do BIKESHARE: lê a configuração, recarrega o estado salvo,
 * cria os serviços de cada assunto e cuida de zerar e encerrar o sistema.
 * <p>
 * Não executa casos de uso: eles ficam nos serviços ({@link ServicoUsuarios},
 * {@link ServicoEstacoes}, {@link ServicoAlugueis}), que a Facade chama diretamente.
 */
public class Bikeshare {
    private final Configuracao config;
    private final Persistencia persistencia;
    private final EstadoSistema estado;
    private final ServicoUsuarios usuarios;
    private final ServicoEstacoes estacoes;
    private final ServicoAlugueis alugueis;
    private final ServicoPlanos planos;
    private final ExecutorDeComandos executor;
    private final HistoricoDeComandos historico = new HistoricoDeComandos();

    private Bikeshare(Configuracao config, Persistencia persistencia, EstadoSistema estado) {
        this.config = config;
        this.persistencia = persistencia;
        this.estado = estado;
        this.executor = new ExecutorDeComandos(estado, historico);
        this.usuarios = new ServicoUsuarios(estado, executor);
        this.estacoes = new ServicoEstacoes(estado, executor, config);
        this.alugueis = new ServicoAlugueis(estado, executor, config);
        this.planos = new ServicoPlanos(estado, executor);
    }

    /**
     * Inicia o sistema: lê a configuração e recarrega o estado salvo pela execução anterior.
     * As tarifas atuais da configuração passam a valer também para os planos padrão já salvos.
     *
     * @throws BikeshareException se a configuração ou o arquivo salvo estiverem inválidos
     */
    public static Bikeshare iniciar() throws BikeshareException {
        Configuracao config = Configuracao.carregar(Configuracao.ARQUIVO_PADRAO);
        Persistencia persistencia = new Persistencia(config.getArquivoEstado());
        EstadoSistema estado = persistencia.carregar(config);
        estado.aplicarConfiguracao(config);
        return new Bikeshare(config, persistencia, estado);
    }

    public ServicoUsuarios getUsuarios() { return usuarios; }
    public ServicoEstacoes getEstacoes() { return estacoes; }
    public ServicoAlugueis getAlugueis() { return alugueis; }
    public ServicoPlanos getPlanos() { return planos; }

    /**
     * Descarta todo o estado (memória e arquivo salvo) e recomeça os contadores de id.
     * Passa pelo executor como qualquer comando, então também pode ser desfeito.
     */
    public void zerar() throws BikeshareException {
        executor.executar(() -> {
            estado.restaurar(new EstadoSistema(config));
            persistencia.apagar();
        });
    }

    /** Desfaz o último comando que alterou o estado (US16). */
    public void desfazer() throws BikeshareException {
        historico.desfazer(estado);
    }

    /** Refaz o último comando desfeito (US16). */
    public void refazer() throws BikeshareException {
        historico.refazer(estado);
    }

    /** Salva o estado atual em disco para a próxima execução. */
    public void encerrar() throws BikeshareException {
        persistencia.salvar(estado);
    }
}
