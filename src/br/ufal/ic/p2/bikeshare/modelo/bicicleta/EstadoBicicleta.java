package br.ufal.ic.p2.bikeshare.modelo.bicicleta;

import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaIndisponivelException;

/**
 * Estados da bicicleta (diagrama do PDF), no padrão State: cada estado decide se a bicicleta
 * pode sair da estação. Só a disponível pode; em uso ou em manutenção, não.
 * Uma bicicleta removida sai do sistema, então não tem estado próprio.
 */
public enum EstadoBicicleta {
    DISPONIVEL("disponivel") {
        @Override
        public boolean permiteRetirada() {
            return true;
        }
    },
    EM_USO("emUso"),
    EM_MANUTENCAO("emManutencao");

    private final String token;

    EstadoBicicleta(String token) {
        this.token = token;
    }

    /** Se uma bicicleta neste estado pode ser retirada. Padrão: não pode. */
    public boolean permiteRetirada() {
        return false;
    }

    /** @throws BicicletaIndisponivelException se uma bicicleta neste estado não pode ser retirada */
    public void validarRetirada() throws BicicletaIndisponivelException {
        if (!permiteRetirada()) {
            throw new BicicletaIndisponivelException();
        }
    }

    @Override
    public String toString() {
        return token;
    }
}
