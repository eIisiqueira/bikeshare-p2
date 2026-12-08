package br.ufal.ic.p2.bikeshare.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.persistencia.Persistencia;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;

/**
 * Executa os comandos que alteram o estado de forma atômica (padrão Memento).
 * <p>
 * Antes de cada comando o estado é copiado; se o comando lançar qualquer exceção, o estado volta
 * a ser exatamente o anterior, então uma operação recusada nunca deixa rastro. É o ponto central
 * por onde passarão também o desfazer/refazer (US16).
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

    public ExecutorDeComandos(EstadoSistema estado) {
        this.estado = estado;
    }

    public <T> T executar(Comando<T> comando) throws BikeshareException {
        EstadoSistema antes = Persistencia.copiar(estado);
        try {
            return comando.executar();
        } catch (BikeshareException | RuntimeException erro) {
            estado.restaurar(antes);
            throw erro;
        }
    }

    public void executar(ComandoSemRetorno comando) throws BikeshareException {
        executar(() -> {
            comando.executar();
            return null;
        });
    }
}
