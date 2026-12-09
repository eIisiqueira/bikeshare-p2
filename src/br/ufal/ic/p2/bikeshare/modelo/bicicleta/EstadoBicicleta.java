package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaIndisponivelException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaJaEmManutencaoException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaNaoEmManutencaoException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.DefeitoEmBicicletaEmUsoException;

/**
 * Estados da bicicleta (diagrama do PDF), no padrão State: cada estado decide o que pode
 * acontecer com a bicicleta nele e para qual estado ela vai.
 * <ul>
 *   <li>disponível: pode ser retirada ou removida; um defeito a leva para manutenção;</li>
 *   <li>em uso: não aceita defeito até ser devolvida;</li>
 *   <li>em manutenção: só sai dela quando a manutenção é concluída, voltando a ficar disponível.</li>
 * </ul>
 * Uma bicicleta removida sai do sistema, então não tem estado próprio.
 */
public enum EstadoBicicleta {
    DISPONIVEL("disponivel") {
        @Override
        public boolean permiteRetirada() {
            return true;
        }

        @Override
        public EstadoBicicleta lancarDefeito() {
            return EM_MANUTENCAO;
        }
    },
    EM_USO("emUso") {
        @Override
        public EstadoBicicleta lancarDefeito() throws DefeitoEmBicicletaEmUsoException {
            throw new DefeitoEmBicicletaEmUsoException();
        }
    },
    EM_MANUTENCAO("emManutencao") {
        @Override
        public EstadoBicicleta lancarDefeito() throws BicicletaJaEmManutencaoException {
            throw new BicicletaJaEmManutencaoException();
        }

        @Override
        public EstadoBicicleta concluirManutencao() {
            return DISPONIVEL;
        }
    };

    private final String token;

    EstadoBicicleta(String token) {
        this.token = token;
    }

    /** Se uma bicicleta neste estado pode ser retirada ou removida. Padrão: não pode. */
    public boolean permiteRetirada() {
        return false;
    }

    /** @throws BicicletaIndisponivelException se a bicicleta não está disponível neste estado */
    public void validarDisponivel() throws BicicletaIndisponivelException {
        if (!permiteRetirada()) {
            throw new BicicletaIndisponivelException();
        }
    }

    /**
     * Estado para o qual a bicicleta vai quando um defeito é relatado.
     *
     * @throws BikeshareException se neste estado não se pode lançar defeito (em uso ou já em manutenção)
     */
    public abstract EstadoBicicleta lancarDefeito() throws BikeshareException;

    /**
     * Estado para o qual a bicicleta vai quando a manutenção é concluída.
     *
     * @throws BicicletaNaoEmManutencaoException se a bicicleta não está em manutenção. Padrão: não está.
     */
    public EstadoBicicleta concluirManutencao() throws BicicletaNaoEmManutencaoException {
        throw new BicicletaNaoEmManutencaoException();
    }

    @Override
    public String toString() {
        return token;
    }
}
