package br.ufal.ic.p2.bikeshare.servico.atributo;

import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;

/**
 * Atributos de usuário consultáveis por {@code getAtributoUsuario}.
 * <p>
 * Os dados do documento (CPF, CNPJ, razão social) e do método de pagamento são respondidos
 * pelos objetos responsáveis por eles: se não se aplicam, é o próprio objeto que recusa.
 */
public final class AtributosUsuario {
    private static final String SEM_ALUGUEL = "nenhum";

    private static final TabelaDeAtributos<Usuario> TABELA = new TabelaDeAtributos<Usuario>()
            .com("nome", Usuario::getNome)
            .com("email", Usuario::getEmail)
            .com("senha", Usuario::getSenha)
            .com("tipo", Usuario::getTipo)
            .com("estado", usuario -> usuario.getEstado().toString())
            .com("plano", usuario -> usuario.getPlano().getNome())
            .com("mensalidade", usuario -> Formatador.dinheiro(usuario.getMensalidade()))
            .com("aluguelAtivo", usuario -> usuario.getAluguelAtivo().map(Aluguel::getId).orElse(SEM_ALUGUEL))
            .com("totalPendencias", usuario -> Formatador.dinheiro(usuario.getPendencias()))
            .com("cpf", Usuario::getCpf)
            .com("cnpj", Usuario::getCnpj)
            .com("razaoSocial", Usuario::getRazaoSocial)
            .com("metodoPagamento", usuario -> usuario.getMetodoPagamento().getNome())
            .com("numeroCartao", usuario -> usuario.getMetodoPagamento().getNumeroCartao())
            .com("validadeCartao", usuario -> usuario.getMetodoPagamento().getValidadeCartao())
            .com("chavePix", usuario -> usuario.getMetodoPagamento().getChavePix())
            .com("saldo", usuario -> Formatador.dinheiro(usuario.getMetodoPagamento().getSaldo()));

    private AtributosUsuario() {
    }

    /** @throws BikeshareException atributo inexistente ou que não se aplica a este usuário */
    public static String ler(Usuario usuario, String atributo) throws BikeshareException {
        return TABELA.ler(usuario, atributo);
    }
}
