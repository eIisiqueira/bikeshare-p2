package br.ufal.ic.p2.bikeshare.repositorio;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.IdUsuarioNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.UsuarioNaoExisteException;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

import java.util.Optional;

/** Usuários cadastrados, com ids U1, U2, ... */
public final class RepositorioUsuarios extends RepositorioComId<Usuario> {
    private static final long serialVersionUID = 1L;

    public RepositorioUsuarios() {
        super("U");
    }

    @Override
    protected String chaveDe(Usuario usuario) {
        return usuario.getId();
    }

    @Override
    protected BikeshareException chaveVazia() {
        return new IdUsuarioNuloException();
    }

    @Override
    protected BikeshareException naoEncontrado() {
        return new UsuarioNaoExisteException();
    }

    /** Usuário dono do email (sem diferenciar maiúsculas), se houver. */
    public Optional<Usuario> procurarPorEmail(String email) {
        return todos().stream().filter(usuario -> usuario.usaEmail(email)).findFirst();
    }
}
