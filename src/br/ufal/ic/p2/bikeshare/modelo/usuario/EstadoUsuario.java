package br.ufal.ic.p2.bikeshare.modelo.usuario;

import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioInadimplenteException;

/**
 * Estados do usuário (diagrama do PDF), no padrão State: cada estado decide se o usuário
 * pode começar uma corrida. O ativo pode; o inadimplente não.
 */
public enum EstadoUsuario {
    ATIVO("ativo"),
    INADIMPLENTE("inadimplente") {
        @Override
        public void validarNovoAluguel() throws UsuarioInadimplenteException {
            throw new UsuarioInadimplenteException();
        }
    };

    private final String token;

    EstadoUsuario(String token) {
        this.token = token;
    }

    /** @throws UsuarioInadimplenteException se um usuário neste estado não pode alugar. Padrão: pode. */
    public void validarNovoAluguel() throws UsuarioInadimplenteException {
        // usuário ativo pode iniciar uma corrida
    }

    @Override
    public String toString() {
        return token;
    }
}
