package br.ufal.ic.p2.bikeshare.sistema;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.sistema.NaoHaComandoADesfazerException;
import br.ufal.ic.p2.bikeshare.excecao.sistema.NaoHaComandoARefazerException;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.repositorio.Persistencia;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Desfazer e refazer (US16), no padrão Memento: guarda cópias do estado do sistema em duas
 * pilhas, sem precisar saber o que cada comando fez.
 * <ul>
 *   <li>cada comando bem-sucedido empilha a cópia de antes dele em "desfazer" e esvazia "refazer";</li>
 *   <li>desfazer volta à última cópia e guarda o estado atual em "refazer"; refazer faz o inverso.</li>
 * </ul>
 * O histórico vive só na memória: depois de reiniciar o sistema, não há o que desfazer.
 */
public class HistoricoDeComandos {
    private final Deque<EstadoSistema> desfazer = new ArrayDeque<>();
    private final Deque<EstadoSistema> refazer = new ArrayDeque<>();

    /** Registra o estado de antes de um comando que deu certo. Um comando novo invalida o "refazer". */
    public void registrar(EstadoSistema antesDoComando) {
        desfazer.push(antesDoComando);
        refazer.clear();
    }

    /** @throws NaoHaComandoADesfazerException se nenhum comando foi executado desde o início */
    public void desfazer(EstadoSistema estado) throws BikeshareException {
        if (desfazer.isEmpty()) {
            throw new NaoHaComandoADesfazerException();
        }
        trocar(estado, desfazer, refazer);
    }

    /** @throws NaoHaComandoARefazerException se não há comando desfeito para refazer */
    public void refazer(EstadoSistema estado) throws BikeshareException {
        if (refazer.isEmpty()) {
            throw new NaoHaComandoARefazerException();
        }
        trocar(estado, refazer, desfazer);
    }

    /** Guarda o estado atual em {@code destino} e volta à última cópia de {@code origem}. */
    private static void trocar(EstadoSistema estado, Deque<EstadoSistema> origem, Deque<EstadoSistema> destino)
            throws BikeshareException {
        destino.push(Persistencia.copiar(estado));
        estado.restaurar(origem.pop());
    }
}
