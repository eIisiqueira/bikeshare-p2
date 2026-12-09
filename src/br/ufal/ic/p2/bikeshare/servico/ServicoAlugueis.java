package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Datas;
import br.ufal.ic.p2.bikeshare.conversao.Formatador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.DataFinalAnteriorAInicialException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;
import br.ufal.ic.p2.bikeshare.repositorio.EstadoSistema;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioAlugueis;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioBicicletas;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioEstacoes;
import br.ufal.ic.p2.bikeshare.repositorio.RepositorioUsuarios;
import br.ufal.ic.p2.bikeshare.servico.atributo.AtributosAluguel;
import br.ufal.ic.p2.bikeshare.sistema.ExecutorDeComandos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Casos de uso de aluguel (US8 e US9): retirada, devolução e consulta de aluguel.
 * Alterações passam pelo {@link ExecutorDeComandos}.
 */
public class ServicoAlugueis {
    private final RepositorioUsuarios usuarios;
    private final RepositorioEstacoes estacoes;
    private final RepositorioBicicletas bicicletas;
    private final RepositorioAlugueis alugueis;
    private final ExecutorDeComandos executor;
    private final Configuracao config;

    public ServicoAlugueis(EstadoSistema estado, ExecutorDeComandos executor, Configuracao config) {
        this.usuarios = estado.getUsuarios();
        this.estacoes = estado.getEstacoes();
        this.bicicletas = estado.getBicicletas();
        this.alugueis = estado.getAlugueis();
        this.executor = executor;
        this.config = config;
    }

    /**
     * Inicia um aluguel. Ordem das verificações: dados de entrada → usuário (inadimplência,
     * aluguel em andamento) → bicicleta na estação → bicicleta pode sair (estado, bateria)
     * → método de pagamento. Só depois de tudo validado o estado é alterado.
     *
     * @return id do aluguel (A1, A2, ...)
     */
    public String retirar(String idUsuario, String idEstacao, String idBicicleta, String data)
            throws BikeshareException {
        return executor.executar(() -> {
            Usuario usuario = usuarios.buscar(idUsuario);
            Estacao estacao = estacoes.buscar(idEstacao);
            Bicicleta bicicleta = bicicletas.buscar(idBicicleta);
            LocalDateTime inicio = Datas.ler(data);
            validarRetirada(usuario, estacao, bicicleta);
            return iniciarAluguel(usuario, estacao, bicicleta, inicio);
        });
    }

    private void validarRetirada(Usuario usuario, Estacao estacao, Bicicleta bicicleta) throws BikeshareException {
        usuario.validarInicioDeAluguel();
        estacao.validarPossui(bicicleta);
        bicicleta.validarRetirada(config);
        usuario.validarPagamentoParaRetirada();
    }

    private String iniciarAluguel(Usuario usuario, Estacao estacao, Bicicleta bicicleta, LocalDateTime inicio)
            throws BikeshareException {
        Aluguel aluguel = new Aluguel(alugueis.novoId(), usuario, bicicleta, estacao, inicio);
        estacao.liberar(bicicleta);
        bicicleta.retirar();
        usuario.iniciarAluguel(aluguel);
        alugueis.adicionar(aluguel);
        return aluguel.getId();
    }

    /** Devolve a bicicleta; o cálculo e as regras de fim de corrida ficam em {@link Aluguel#devolver}. */
    public void devolver(String idAluguel, String idEstacao, String data) throws BikeshareException {
        executor.executar(() -> {
            Aluguel aluguel = alugueis.buscar(idAluguel);
            Estacao destino = estacoes.buscar(idEstacao);
            aluguel.devolver(destino, Datas.ler(data), config);
        });
    }

    public String getAtributoAluguel(String idAluguel, String atributo) throws BikeshareException {
        return AtributosAluguel.ler(alugueis.buscar(idAluguel), atributo);
    }

    /**
     * Relatório de faturamento (US15): soma do que foi cobrado nas devoluções entre os dois
     * dias, incluídos. A data inicial é validada antes da final.
     *
     * @throws BikeshareException data vazia ou inválida, ou data final anterior à inicial
     */
    public String getTotalFaturado(String dataInicial, String dataFinal) throws BikeshareException {
        LocalDate primeiroDia = Datas.lerDia(dataInicial);
        LocalDate ultimoDia = Datas.lerDia(dataFinal);
        if (ultimoDia.isBefore(primeiroDia)) {
            throw new DataFinalAnteriorAInicialException();
        }
        BigDecimal total = alugueis.listar().stream()
                .map(aluguel -> aluguel.faturadoEntre(primeiroDia, ultimoDia))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Formatador.dinheiro(total);
    }
}
