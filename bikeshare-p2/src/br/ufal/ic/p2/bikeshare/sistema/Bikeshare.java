package br.ufal.ic.p2.bikeshare.sistema;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.persistencia.Persistencia;
import br.ufal.ic.p2.bikeshare.servico.ServicoAlugueis;
import br.ufal.ic.p2.bikeshare.servico.ServicoEstacoes;
import br.ufal.ic.p2.bikeshare.servico.ServicoUsuarios;

import java.nio.file.Path;

/**
 * Coordenador do BIKESHARE: dono do estado do sistema, da persistência e da execução dos comandos.
 * <p>
 * Todo comando que altera o estado passa por {@link #executar}: o estado é copiado antes e,
 * se o comando falhar, volta a ser exatamente o anterior (nenhuma falha deixa rastro). Consultas
 * são repassadas direto. A regra de cada caso de uso fica no serviço do assunto
 * ({@link ServicoUsuarios}, {@link ServicoEstacoes}, {@link ServicoAlugueis}).
 */
public class Bikeshare {
    static final Path ARQUIVO_ESTADO = Path.of("bikeshare_estado.ser");

    private final Configuracao config;
    private final Persistencia persistencia;
    private final EstadoSistema estado;
    private final ServicoUsuarios usuarios;
    private final ServicoEstacoes estacoes;
    private final ServicoAlugueis alugueis;

    /**
     * Lê a configuração e recarrega o estado salvo pela execução anterior.
     *
     * @throws BikeshareException se a configuração ou o arquivo salvo estiverem inválidos
     */
    public Bikeshare() throws BikeshareException {
        config = Configuracao.carregar(Configuracao.ARQUIVO_PADRAO);
        persistencia = new Persistencia(ARQUIVO_ESTADO);
        estado = persistencia.carregar(config);
        usuarios = new ServicoUsuarios(estado);
        estacoes = new ServicoEstacoes(estado, config);
        alugueis = new ServicoAlugueis(estado, config);
    }

    // ---------------------------------------------------------------- execução atômica

    @FunctionalInterface
    private interface Comando<T> {
        T executar() throws BikeshareException;
    }

    @FunctionalInterface
    private interface ComandoSemRetorno {
        void executar() throws BikeshareException;
    }

    private <T> T executar(Comando<T> comando) throws BikeshareException {
        EstadoSistema antes = Persistencia.copiar(estado);
        try {
            return comando.executar();
        } catch (BikeshareException | RuntimeException e) {
            estado.restaurar(antes);
            throw e;
        }
    }

    private void executar(ComandoSemRetorno comando) throws BikeshareException {
        executar(() -> {
            comando.executar();
            return null;
        });
    }

    // ---------------------------------------------------------------- usuários (US1 a US4)

    public String criarUsuarioPessoaFisica(String nome, String email, String senha, String tipo, String cpf,
                                           String plano, String mensalidade) throws BikeshareException {
        return executar(() -> usuarios.criarPessoaFisica(nome, email, senha, tipo, cpf, plano, mensalidade));
    }

    public String criarUsuarioPessoaJuridica(String nome, String email, String senha, String tipo, String cnpj,
                                             String razaoSocial, String plano, String mensalidade)
            throws BikeshareException {
        return executar(() -> usuarios.criarPessoaJuridica(nome, email, senha, tipo, cnpj, razaoSocial,
                plano, mensalidade));
    }

    public String getAtributoUsuario(String usuario, String atributo) throws BikeshareException {
        return usuarios.getAtributo(usuario, atributo);
    }

    public String getUsuarioPorEmail(String email) throws BikeshareException {
        return usuarios.getPorEmail(email);
    }

    public void alterarUsuario(String usuario, String atributo, String valor) throws BikeshareException {
        executar(() -> usuarios.alterar(usuario, atributo, valor));
    }

    public void alterarMetodoPagamento(String usuario, String atributo, String metodo, String... dados)
            throws BikeshareException {
        executar(() -> usuarios.alterarMetodoPagamento(usuario, atributo, metodo, dados));
    }

    public void removerUsuario(String usuario) throws BikeshareException {
        executar(() -> usuarios.remover(usuario));
    }

    // ---------------------------------------------------------------- estações e bicicletas (US5 a US7)

    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        return executar(() -> estacoes.criarEstacao(nome, endereco, capacidade));
    }

    public void adicionarBicicleta(String estacao, String bicicleta, String tipo, String nivelBateria)
            throws BikeshareException {
        executar(() -> estacoes.adicionarBicicleta(estacao, bicicleta, tipo, nivelBateria));
    }

    public void removerBicicleta(String estacao, String bicicleta) throws BikeshareException {
        executar(() -> estacoes.removerBicicleta(estacao, bicicleta));
    }

    public String getAtributoBicicleta(String bicicleta, String atributo) throws BikeshareException {
        return estacoes.getAtributoBicicleta(bicicleta, atributo);
    }

    public String getEstadoBicicleta(String bicicleta) throws BikeshareException {
        return estacoes.getEstadoBicicleta(bicicleta);
    }

    public String getBicicletasDisponiveis(String estacao) throws BikeshareException {
        return estacoes.getBicicletasDisponiveis(estacao);
    }

    public String getVagasDisponiveis(String estacao) throws BikeshareException {
        return estacoes.getVagasDisponiveis(estacao);
    }

    // ---------------------------------------------------------------- aluguéis (US8 e US9)

    public String retirarBicicleta(String usuario, String estacao, String bicicleta, String data)
            throws BikeshareException {
        return executar(() -> alugueis.retirar(usuario, estacao, bicicleta, data));
    }

    public void devolverBicicleta(String aluguel, String estacao, String data) throws BikeshareException {
        executar(() -> alugueis.devolver(aluguel, estacao, data));
    }

    public String getAtributoAluguel(String aluguel, String atributo) throws BikeshareException {
        return alugueis.getAtributoAluguel(aluguel, atributo);
    }

    // ---------------------------------------------------------------- ciclo de vida

    /** Descarta todo o estado (memória e arquivo salvo) e recomeça os contadores de id. */
    public void zerar() throws BikeshareException {
        estado.restaurar(new EstadoSistema(config));
        persistencia.apagar();
    }

    /** Salva o estado atual em disco para a próxima execução. */
    public void encerrar() throws BikeshareException {
        persistencia.salvar(estado);
    }
}
