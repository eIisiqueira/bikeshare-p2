package br.ufal.ic.p2.bikeshare.persistencia;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.sistema.FalhaAoApagarEstadoException;
import br.ufal.ic.p2.bikeshare.excecao.sistema.FalhaAoCarregarEstadoException;
import br.ufal.ic.p2.bikeshare.excecao.sistema.FalhaAoSalvarEstadoException;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Salva, carrega e copia o {@link EstadoSistema} com {@code java.io.Serializable} (PDF §10).
 * Como o grafo de objetos é gravado de uma vez, usuários, estações, bicicletas, aluguéis,
 * planos e contadores de id voltam exatamente como estavam.
 * <p>
 * Nenhuma falha é escondida: arquivo corrompido ou impossível de gravar gera exceção.
 */
public class Persistencia {
    private final Path arquivo;

    public Persistencia(Path arquivo) {
        this.arquivo = arquivo;
    }

    /**
     * Carrega o estado salvo. Só a <b>ausência</b> do arquivo faz o sistema começar vazio.
     *
     * @throws BikeshareException se o arquivo existir mas não puder ser lido
     */
    public EstadoSistema carregar(Configuracao config) throws BikeshareException {
        if (!Files.exists(arquivo)) {
            return new EstadoSistema(config);
        }
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            return ler(entrada);
        } catch (IOException | ClassNotFoundException | ClassCastException erro) {
            throw new FalhaAoCarregarEstadoException(erro);
        }
    }

    /** Grava o estado atual em disco. */
    public void salvar(EstadoSistema estado) throws FalhaAoSalvarEstadoException {
        try (OutputStream saida = Files.newOutputStream(arquivo)) {
            escrever(estado, saida);
        } catch (IOException erro) {
            throw new FalhaAoSalvarEstadoException(erro);
        }
    }

    /** Apaga o arquivo salvo, se existir. */
    public void apagar() throws FalhaAoApagarEstadoException {
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException erro) {
            throw new FalhaAoApagarEstadoException(erro);
        }
    }

    /** Cópia profunda do estado, independente do original (usada para restaurar após uma falha). */
    public static EstadoSistema copiar(EstadoSistema estado) throws FalhaAoSalvarEstadoException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            escrever(estado, bytes);
            return ler(new ByteArrayInputStream(bytes.toByteArray()));
        } catch (IOException | ClassNotFoundException erro) {
            throw new FalhaAoSalvarEstadoException(erro);
        }
    }

    private static void escrever(EstadoSistema estado, OutputStream destino) throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(destino)) {
            saida.writeObject(estado);
        }
    }

    private static EstadoSistema ler(InputStream origem) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(origem)) {
            return (EstadoSistema) entrada.readObject();
        }
    }
}
