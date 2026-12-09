package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.io.Serializable;

/**
 * Reúne os repositórios do sistema. É este objeto que é salvo em disco e copiado antes de
 * cada comando: como todos os repositórios ficam juntos, uma cópia guarda o sistema inteiro
 * de forma consistente (as entidades se referenciam entre si).
 * <p>
 * Não guarda entidades nem regras por conta própria: cada assunto tem o seu repositório.
 */
public final class EstadoSistema implements Serializable {
    private static final long serialVersionUID = 2L;

    private final RepositorioUsuarios usuarios = new RepositorioUsuarios();
    private final RepositorioEstacoes estacoes = new RepositorioEstacoes();
    private final RepositorioBicicletas bicicletas = new RepositorioBicicletas();
    private final RepositorioAlugueis alugueis = new RepositorioAlugueis();
    private final RepositorioPlanos planos = new RepositorioPlanos();

    /** Estado inicial: vazio, só com os planos avulso e assinante. */
    public EstadoSistema(Configuracao config) throws BikeshareException {
        planos.adicionar(Plano.semMensalidade(RepositorioPlanos.AVULSO, 0, config.getTarifaMinutoAvulso()));
        planos.adicionar(Plano.comMensalidade(RepositorioPlanos.ASSINANTE, config.getFranquiaAssinante(),
                config.getExcedenteAssinante(), config.getMensalidadePadraoAssinante()));
    }

    /**
     * Volta a ter exatamente o conteúdo de outro estado (usado ao restaurar e ao zerar).
     * Os repositórios continuam sendo os mesmos objetos, então os serviços que os usam
     * passam a enxergar o conteúdo restaurado.
     */
    public void restaurar(EstadoSistema outro) {
        usuarios.restaurar(outro.usuarios);
        estacoes.restaurar(outro.estacoes);
        bicicletas.restaurar(outro.bicicletas);
        alugueis.restaurar(outro.alugueis);
        planos.restaurar(outro.planos);
    }

    public RepositorioUsuarios getUsuarios() { return usuarios; }
    public RepositorioEstacoes getEstacoes() { return estacoes; }
    public RepositorioBicicletas getBicicletas() { return bicicletas; }
    public RepositorioAlugueis getAlugueis() { return alugueis; }
    public RepositorioPlanos getPlanos() { return planos; }
}
