package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.io.Serializable;
import java.util.List;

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

    /** Estado inicial: vazio, só com os planos padrão (avulso e assinante). */
    public EstadoSistema(Configuracao config) throws BikeshareException {
        for (Plano padrao : planosPadrao(config)) {
            planos.adicionar(padrao);
        }
    }

    /**
     * Faz os planos padrão seguirem as tarifas da configuração atual. Usado ao recarregar um
     * estado salvo: sem isso, uma tarifa trocada no {@code bikeshare.properties} só valeria
     * depois de apagar o arquivo salvo. Usuários continuam no mesmo objeto de plano, e quem
     * já contratou o assinante mantém a mensalidade contratada.
     */
    public void aplicarConfiguracao(Configuracao config) throws BikeshareException {
        for (Plano padrao : planosPadrao(config)) {
            planos.buscar(padrao.getNome()).reajustarPara(padrao);
        }
    }

    private static List<Plano> planosPadrao(Configuracao config) throws BikeshareException {
        return List.of(
                Plano.semMensalidade(RepositorioPlanos.AVULSO, 0, config.getTarifaMinutoAvulso()),
                Plano.comMensalidade(RepositorioPlanos.ASSINANTE, config.getFranquiaAssinante(),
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
