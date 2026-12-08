package br.ufal.ic.p2.bikeshare.modelo.usuario;

import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.CnpjInvalidoException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.CnpjNuloException;
import br.ufal.ic.p2.bikeshare.excecao.usuario.RazaoSocialNulaException;
import br.ufal.ic.p2.bikeshare.modelo.plano.Plano;

import java.math.BigDecimal;

/**
 * Usuário pessoa jurídica, identificado por CNPJ (00.000.000/0000-00 ou 14 dígitos)
 * e razão social. Cada aluguel continua individual.
 */
public class UsuarioPessoaJuridica extends Usuario {
    private static final long serialVersionUID = 1L;
    public static final String TIPO = "pessoaJuridica";
    private static final String FORMATO_CNPJ = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}|\\d{14}";

    private final String cnpj;
    private final String razaoSocial;

    /** @throws BikeshareException dados comuns inválidos, CNPJ vazio/fora do formato ou razão social vazia */
    public UsuarioPessoaJuridica(String id, String nome, String email, String senha, Plano plano,
                                 BigDecimal mensalidade, String cnpj, String razaoSocial) throws BikeshareException {
        super(id, nome, email, senha, plano, mensalidade);
        Validador.obrigatorio(cnpj, CnpjNuloException::new);
        Validador.formato(cnpj, FORMATO_CNPJ, CnpjInvalidoException::new);
        this.cnpj = cnpj;
        this.razaoSocial = Validador.obrigatorio(razaoSocial, RazaoSocialNulaException::new);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected String getCnpj() {
        return cnpj;
    }

    @Override
    protected String getRazaoSocial() {
        return razaoSocial;
    }
}
