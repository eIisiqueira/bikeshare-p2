package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.AluguelNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.aluguel.IdAluguelNuloException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.IdBicicletaNuloException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoNaoExisteException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.IdEstacaoNuloException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.IdUsuarioNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tudo o que o sistema guarda: usuários, estações, bicicletas, aluguéis, planos e os
 * contadores de id. É este objeto que é salvo em disco e copiado antes de cada comando.
 * <p>
 * Só guarda e encontra; nenhuma regra de negócio fica aqui. Os mapas internos nunca
 * saem desta classe: quem precisa de uma entidade pede por id.
 */
public class EstadoSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String PLANO_AVULSO = "avulso";
    public static final String PLANO_ASSINANTE = "assinante";

    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final Map<String, Estacao> estacoes = new LinkedHashMap<>();
    private final Map<String, Bicicleta> bicicletas = new LinkedHashMap<>();
    private final Map<String, Aluguel> alugueis = new LinkedHashMap<>();
    private final Map<String, Plano> planos = new LinkedHashMap<>();
    private int proximoUsuario = 1;
    private int proximaEstacao = 1;
    private int proximoAluguel = 1;

    /** Estado inicial: vazio, só com os planos avulso e assinante. */
    public EstadoSistema(Configuracao config) throws BikeshareException {
        adicionar(new Plano(PLANO_AVULSO, 0, config.getTarifaMinutoAvulso(), null));
        adicionar(new Plano(PLANO_ASSINANTE, config.getFranquiaAssinante(),
                config.getExcedenteAssinante(), config.getMensalidadePadraoAssinante()));
    }

    /** Volta a ter exatamente o conteúdo de outro estado (usado ao restaurar e ao zerar). */
    public void restaurar(EstadoSistema outro) {
        copiar(outro.usuarios, usuarios);
        copiar(outro.estacoes, estacoes);
        copiar(outro.bicicletas, bicicletas);
        copiar(outro.alugueis, alugueis);
        copiar(outro.planos, planos);
        proximoUsuario = outro.proximoUsuario;
        proximaEstacao = outro.proximaEstacao;
        proximoAluguel = outro.proximoAluguel;
    }

    private static <T> void copiar(Map<String, T> origem, Map<String, T> destino) {
        destino.clear();
        destino.putAll(origem);
    }

    // ---------------------------------------------------------------- ids

    public String novoIdUsuario() { return "U" + proximoUsuario++; }
    public String novoIdEstacao() { return "E" + proximaEstacao++; }
    public String novoIdAluguel() { return "A" + proximoAluguel++; }

    // ---------------------------------------------------------------- usuários

    public void adicionar(Usuario usuario) { usuarios.put(usuario.getId(), usuario); }
    public void remover(Usuario usuario) { usuarios.remove(usuario.getId()); }

    public Usuario buscarUsuario(String id) throws BikeshareException {
        return buscar(usuarios, id, IdUsuarioNuloException::new, UsuarioNaoExisteException::new);
    }

    /** Usuário dono do email (sem diferenciar maiúsculas), ou {@code null} se ninguém usa. */
    public Usuario procurarUsuarioPorEmail(String email) {
        for (Usuario usuario : usuarios.values()) {
            if (usuario.usaEmail(email)) {
                return usuario;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- estações e bicicletas

    public void adicionar(Estacao estacao) { estacoes.put(estacao.getId(), estacao); }

    public Estacao buscarEstacao(String id) throws BikeshareException {
        return buscar(estacoes, id, IdEstacaoNuloException::new, EstacaoNaoExisteException::new);
    }

    public void adicionar(Bicicleta bicicleta) { bicicletas.put(bicicleta.getId(), bicicleta); }
    public void remover(Bicicleta bicicleta) { bicicletas.remove(bicicleta.getId()); }
    public boolean existeBicicleta(String id) { return bicicletas.containsKey(id); }

    public Bicicleta buscarBicicleta(String id) throws BikeshareException {
        return buscar(bicicletas, id, IdBicicletaNuloException::new, BicicletaNaoExisteException::new);
    }

    // ---------------------------------------------------------------- aluguéis e planos

    public void adicionar(Aluguel aluguel) { alugueis.put(aluguel.getId(), aluguel); }

    public Aluguel buscarAluguel(String id) throws BikeshareException {
        return buscar(alugueis, id, IdAluguelNuloException::new, AluguelNaoExisteException::new);
    }

    public void adicionar(Plano plano) { planos.put(plano.getNome(), plano); }

    /** @throws PlanoInvalidoException se o nome estiver vazio ou não houver plano com ele */
    public Plano buscarPlano(String nome) throws PlanoInvalidoException {
        Plano plano = Validador.vazio(nome) ? null : planos.get(nome);
        return Validador.presente(plano, PlanoInvalidoException::new);
    }

    private static <T> T buscar(Map<String, T> mapa, String id, Supplier<? extends BikeshareException> seIdNulo,
                                Supplier<? extends BikeshareException> seNaoExiste) throws BikeshareException {
        Validador.obrigatorio(id, seIdNulo);
        return Validador.presente(mapa.get(id), seNaoExiste);
    }
}
