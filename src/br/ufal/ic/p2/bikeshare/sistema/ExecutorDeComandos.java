package br.ufal.ic.p2.bikeshare.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.repositorio.Persistencia;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;

/**
 * Executa os comandos que alteram o estado de forma atômica (padrão Memento).
 * <p>
 * Antes de cada comando o estado é copiado. Se o comando lançar qualquer exceção, o estado volta
 * a ser exatamente o anterior, então uma operação recusada nunca deixa rastro nem entra no
 * histórico. Se der certo, a cópia vai para o {@link HistoricoDeComandos}, que permite desfazê-lo.
 * Consultas não passam por aqui, por isso também não entram no histórico.
 */
public class ExecutorDeComandos {

    /** Comando que altera o estado e devolve um resultado (ex.: o id criado). */
    @FunctionalInterface
    public interface Comando<T> {
        T executar() throws BikeshareException;
    }

    /** Comando que altera o estado sem devolver resultado. */
    @FunctionalInterface
    public interface ComandoSemRetorno {
        void executar() throws BikeshareException;
    }

    private final EstadoSistema estado;
    private final HistoricoDeComandos historico;

    public ExecutorDeComandos(EstadoSistema estado, HistoricoDeComandos historico) {
        this.estado = estado;
        this.historico = historico;
    }

    public <T> T executar(Comando<T> comando) throws BikeshareException {
        EstadoSistema antes = Persistencia.copiar(estado);
        T resultado;
        try {
            resultado = comando.executar();
        } catch (BikeshareException | RuntimeException erro) {
            estado.restaurar(antes);
            throw erro;
        }
        historico.registrar(antes);
        return resultado;
    }

    public void executar(ComandoSemRetorno comando) throws BikeshareException {
        executar(() -> {
            comando.executar();
            return null;
        });
    }
}
