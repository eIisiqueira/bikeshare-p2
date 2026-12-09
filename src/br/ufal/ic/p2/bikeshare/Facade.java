package br.ufal.ic.p2.bikeshare;

import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.servico.ServicoAlugueis;
import br.ufal.ic.p2.bikeshare.servico.ServicoEstacoes;
import br.ufal.ic.p2.bikeshare.servico.ServicoPlanos;
import br.ufal.ic.p2.bikeshare.servico.ServicoUsuarios;
import br.ufal.ic.p2.bikeshare.sistema.Bikeshare;

/**
 * Ponto único de entrada do BIKESHARE (RNF BS01), chamado pelos scripts do EasyAccept.
 * <p>
 * Cada método só repassa a chamada para o serviço do assunto (usuários, estações, aluguéis ou planos) ou,
 * no ciclo de vida, para o {@link Bikeshare}. A Facade não valida, não calcula, não guarda dados
 * e não mexe em arquivos: quem monta o sistema e recarrega o estado é {@link Bikeshare#iniciar()}.
 */
public class Facade {

    private static final String AINDA_NAO_IMPLEMENTADO = "Ainda não implementado.";

    private final Bikeshare sistema;
    private final ServicoUsuarios usuarios;
    private final ServicoEstacoes estacoes;
    private final ServicoAlugueis alugueis;
    private final ServicoPlanos planos;

    public Facade() throws BikeshareException {
        sistema = Bikeshare.iniciar();
        usuarios = sistema.getUsuarios();
        estacoes = sistema.getEstacoes();
        alugueis = sistema.getAlugueis();
        planos = sistema.getPlanos();
    }

    // =====================================================================
    // US1 - Cadastro de usuario
    // =====================================================================

    public String criarUsuario(String nome, String email, String senha, String tipo, String cpf)
            throws BikeshareException {
        return usuarios.criarPessoaFisica(nome, email, senha, tipo, cpf, null, null);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo, String cnpj,
                               String razaoSocial) throws BikeshareException {
        return usuarios.criarPessoaJuridica(nome, email, senha, tipo, cnpj, razaoSocial, null, null);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo, String cpf,
                               String plano, String mensalidade) throws BikeshareException {
        return usuarios.criarPessoaFisica(nome, email, senha, tipo, cpf, plano, mensalidade);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo, String cnpj,
                               String razaoSocial, String plano, String mensalidade) throws BikeshareException {
        return usuarios.criarPessoaJuridica(nome, email, senha, tipo, cnpj, razaoSocial, plano,
                mensalidade);
    }

    // =====================================================================
    // US2 - Consulta de usuario
    // =====================================================================

    public String getAtributoUsuario(String usuario, String atributo) throws BikeshareException {
        return usuarios.getAtributo(usuario, atributo);
    }

    public String getUsuarioPorEmail(String email) throws BikeshareException {
        return usuarios.getPorEmail(email);
    }

    // =====================================================================
    // US3 - Alteracao de usuario (inclui metodo de pagamento)
    // =====================================================================

    public void alterarUsuario(String usuario, String atributo, String valor) throws BikeshareException {
        usuarios.alterar(usuario, atributo, valor);
    }

    public void alterarUsuario(String usuario, String atributo, String metodo, String chave)
            throws BikeshareException {
        usuarios.alterarMetodoPagamento(usuario, atributo, metodo, chave);
    }

    public void alterarUsuario(String usuario, String atributo, String metodo, String numero, String validade)
            throws BikeshareException {
        usuarios.alterarMetodoPagamento(usuario, atributo, metodo, numero, validade);
    }

    // =====================================================================
    // US4 - Remocao de usuario
    // =====================================================================

    public void removerUsuario(String usuario) throws BikeshareException {
        usuarios.remover(usuario);
    }

    // =====================================================================
    // US5 - Cadastro de estacao
    // =====================================================================

    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        return estacoes.criarEstacao(nome, endereco, capacidade);
    }

    // =====================================================================
    // US6 - Gestao de bicicletas na estacao
    // =====================================================================

    public void adicionarBicicleta(String estacao, String bicicleta, String tipo) throws BikeshareException {
        estacoes.adicionarBicicleta(estacao, bicicleta, tipo, null);
    }

    public void adicionarBicicleta(String estacao, String bicicleta, String tipo, String nivelBateria)
            throws BikeshareException {
        estacoes.adicionarBicicleta(estacao, bicicleta, tipo, nivelBateria);
    }

    public void removerBicicleta(String estacao, String bicicleta) throws BikeshareException {
        estacoes.removerBicicleta(estacao, bicicleta);
    }

    public String getAtributoBicicleta(String bicicleta, String atributo) throws BikeshareException {
        return estacoes.getAtributoBicicleta(bicicleta, atributo);
    }

    // =====================================================================
    // US7 - Consulta de disponibilidade
    // =====================================================================

    public String getBicicletasDisponiveis(String estacao) throws BikeshareException {
        return estacoes.getBicicletasDisponiveis(estacao);
    }

    public String getVagasDisponiveis(String estacao) throws BikeshareException {
        return estacoes.getVagasDisponiveis(estacao);
    }

    public String getEstadoBicicleta(String bicicleta) throws BikeshareException {
        return estacoes.getEstadoBicicleta(bicicleta);
    }

    // =====================================================================
    // US8 - Retirada de bicicleta
    // =====================================================================

    public String retirarBicicleta(String usuario, String estacao, String bicicleta, String data)
            throws BikeshareException {
        return alugueis.retirar(usuario, estacao, bicicleta, data);
    }

    // =====================================================================
    // US9 - Devolucao de bicicleta
    // =====================================================================

    public void devolverBicicleta(String aluguel, String estacao, String data) throws BikeshareException {
        alugueis.devolver(aluguel, estacao, data);
    }

    // =====================================================================
    // US10 - Consulta de historico de alugueis
    // =====================================================================

    public String getHistoricoAlugueis(String usuario) throws BikeshareException {
        return usuarios.getHistoricoAlugueis(usuario);
    }

    public String getHistoricoAlugueis(String usuario, String atributo) throws BikeshareException {
        return usuarios.getHistoricoAlugueis(usuario, atributo);
    }

    public String getAtributoAluguel(String aluguel, String atributo) throws BikeshareException {
        return alugueis.getAtributoAluguel(aluguel, atributo);
    }

    // =====================================================================
    // US11/US12 - Planos e tarifacao / criacao de novos planos
    // =====================================================================

    public String criarPlano(String nome, String franquiaMinutos, String valorMinutoExcedente, String mensalidade)
            throws BikeshareException {
        return planos.criar(nome, franquiaMinutos, valorMinutoExcedente, mensalidade);
    }

    // =====================================================================
    // US13 - Regras de bloqueio / lancamento manual de penalidade
    // =====================================================================

    public void lancaPenalidade(String usuario, String tipo, String valor, String motivo) throws BikeshareException {
        usuarios.lancarPenalidade(usuario, tipo, valor, motivo);
    }

    // =====================================================================
    // US14 - Lancamento e conclusao de manutencao
    // =====================================================================

    public void lancaDefeito(String bicicleta, String descricao) throws BikeshareException {
        estacoes.lancarDefeito(bicicleta, descricao);
    }

    public void concluiManutencao(String bicicleta) throws BikeshareException {
        estacoes.concluirManutencao(bicicleta);
    }

    // =====================================================================
    // US15 - Relatorios
    // =====================================================================

    public String getTotalFaturado(String dataInicial, String dataFinal) throws BikeshareException {
        return alugueis.getTotalFaturado(dataInicial, dataFinal);
    }

    // =====================================================================
    // US16 - Undo/redo
    // =====================================================================

    public void undo() {
        throw new UnsupportedOperationException(AINDA_NAO_IMPLEMENTADO);
    }

    public void redo() {
        throw new UnsupportedOperationException(AINDA_NAO_IMPLEMENTADO);
    }

    // =====================================================================
    // Ciclo de vida do sistema
    // =====================================================================

    public void zerarSistema() throws BikeshareException {
        sistema.zerar();
    }

    public void encerrarSistema() throws BikeshareException {
        sistema.encerrar();
    }
}
