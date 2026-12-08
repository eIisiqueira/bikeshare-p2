package br.ufal.ic.p2.bikeshare.servico;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Datas;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.modelo.aluguel.Aluguel;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.estacao.Estacao;
import br.ufal.ic.p2.bikeshare.modelo.usuario.Usuario;
import br.ufal.ic.p2.bikeshare.sistema.EstadoSistema;

import java.time.LocalDateTime;

/** Casos de uso de aluguel (US8 e US9): retirada, devolução e consulta de aluguel. */
public class ServicoAlugueis {
    private final EstadoSistema estado;
    private final Configuracao config;

    public ServicoAlugueis(EstadoSistema estado, Configuracao config) {
        this.estado = estado;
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
        Usuario usuario = estado.buscarUsuario(idUsuario);
        Estacao estacao = estado.buscarEstacao(idEstacao);
        Bicicleta bicicleta = estado.buscarBicicleta(idBicicleta);
        LocalDateTime inicio = Datas.ler(data);

        usuario.validarInicioDeAluguel();
        estacao.validarPossui(bicicleta);
        bicicleta.validarRetirada(config);
        usuario.validarPagamentoParaRetirada();

        Aluguel aluguel = new Aluguel(estado.novoIdAluguel(), usuario, bicicleta, estacao, inicio);
        estacao.liberar(bicicleta);
        bicicleta.retirar();
        usuario.iniciarAluguel(aluguel);
        estado.adicionar(aluguel);
        return aluguel.getId();
    }

    /** Devolve a bicicleta; o cálculo e as regras de fim de corrida ficam em {@link Aluguel#devolver}. */
    public void devolver(String idAluguel, String idEstacao, String data) throws BikeshareException {
        Aluguel aluguel = estado.buscarAluguel(idAluguel);
        Estacao destino = estado.buscarEstacao(idEstacao);
        aluguel.devolver(destino, Datas.ler(data), config);
    }

    public String getAtributoAluguel(String idAluguel, String atributo) throws BikeshareException {
        return estado.buscarAluguel(idAluguel).getAtributo(atributo);
    }
}
