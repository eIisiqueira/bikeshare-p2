package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.plano.FranquiaNaoNumericaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.FranquiaNulaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeComCasasDecimaisDemaisException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeNaoNumericaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.MensalidadeNulaException;
import br.ufal.ic.p2.bikeshare.excecao.plano.NomePlanoNuloException;
import br.ufal.ic.p2.bikeshare.excecao.plano.PlanoJaExisteException;
import br.ufal.ic.p2.bikeshare.excecao.plano.ValorMinutoExcedenteNaoNumericoException;
import br.ufal.ic.p2.bikeshare.excecao.plano.ValorMinutoExcedenteNuloException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioPlanos;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

import java.math.BigDecimal;

/**
 * Casos de uso de planos de tarifação (US12): criar novas modalidades em tempo de execução,
 * além dos planos padrão avulso e assinante.
 */
public class ServicoPlanos {
    private final RepositorioPlanos planos;
    private final ExecutorDeComandos executor;

    public ServicoPlanos(EstadoSistema estado, ExecutorDeComandos executor) {
        this.planos = estado.getPlanos();
        this.executor = executor;
    }

    /**
     * Cria um plano com franquia, valor do minuto excedente e mensalidade próprios.
     * <p>
     * Ordem dos erros: nome vazio, plano repetido, e então cada campo na ordem do comando
     * (vazio, não numérico, negativo). Os valores negativos são recusados pelo próprio {@link Plano}.
     *
     * @return o nome do plano criado, que é o seu identificador
     */
    public String criar(String nome, String franquiaMinutos, String valorMinutoExcedente, String mensalidade)
            throws BikeshareException {
        return executor.executar(() -> {
            validarNomeLivre(nome);
            Plano plano = Plano.comMensalidade(nome, lerFranquia(franquiaMinutos),
                    lerValorMinutoExcedente(valorMinutoExcedente), lerMensalidade(mensalidade));
            planos.adicionar(plano);
            return plano.getNome();
        });
    }

    private void validarNomeLivre(String nome) throws BikeshareException {
        Validador.obrigatorio(nome, NomePlanoNuloException::new);
        if (planos.existe(nome)) {
            throw new PlanoJaExisteException();
        }
    }

    /** Franquia em minutos inteiros ("30,5" não é aceito). */
    private static int lerFranquia(String texto) throws BikeshareException {
        Validador.obrigatorio(texto, FranquiaNulaException::new);
        return Validador.inteiro(texto, FranquiaNaoNumericaException::new);
    }

    private static BigDecimal lerValorMinutoExcedente(String texto) throws BikeshareException {
        Validador.obrigatorio(texto, ValorMinutoExcedenteNuloException::new);
        return Validador.decimal(texto, ValorMinutoExcedenteNaoNumericoException::new);
    }

    private static BigDecimal lerMensalidade(String texto) throws BikeshareException {
        Validador.obrigatorio(texto, MensalidadeNulaException::new);
        return Validador.dinheiro(texto, MensalidadeNaoNumericaException::new,
                MensalidadeComCasasDecimaisDemaisException::new);
    }
}
