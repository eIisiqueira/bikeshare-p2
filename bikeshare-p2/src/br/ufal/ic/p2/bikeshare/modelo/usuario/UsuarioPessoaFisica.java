package br.ufal.ic.p2.bikeshare.modelo.usuario;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.CpfInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.CpfNuloException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.math.BigDecimal;

/** Usuário pessoa física, identificado por CPF (000.000.000-00 ou 11 dígitos). */
public class UsuarioPessoaFisica extends Usuario {
    private static final long serialVersionUID = 1L;
    public static final String TIPO = "pessoaFisica";
    private static final String FORMATO_CPF = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{11}";

    private final String cpf;

    /** @throws BikeshareException dados comuns inválidos (ver {@link Usuario}) ou CPF vazio/fora do formato */
    public UsuarioPessoaFisica(String id, String nome, String email, String senha,
                               Plano plano, BigDecimal mensalidade, String cpf) throws BikeshareException {
        super(id, nome, email, senha, plano, mensalidade);
        Validador.obrigatorio(cpf, CpfNuloException::new);
        Validador.formato(cpf, FORMATO_CPF, CpfInvalidoException::new);
        this.cpf = cpf;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected String getCpf() {
        return cpf;
    }
}
