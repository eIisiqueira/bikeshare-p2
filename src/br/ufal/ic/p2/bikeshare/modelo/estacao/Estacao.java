package br.ufal.ic.p2.bikeshare.modelo.estacao;

import br.ufal.ic.p2.bikeshare.configuracao.Configuracao;
import br.ufal.ic.p2.bikeshare.conversao.Validador;
import br.ufal.ic.p2.bikeshare.excecao.BikeshareException;
import br.ufal.ic.p2.bikeshare.excecao.bicicleta.BicicletaForaDaEstacaoException;
import br.ufal.ic.p2.bikeshare.excecao.entrada.NomeNuloException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.CapacidadeNaoNumericaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.CapacidadeNaoPositivaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.CapacidadeNulaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EnderecoNuloException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoCheiaException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.EstacaoSemVagasException;
import br.ufal.ic.p2.bikeshare.excecao.estacao.IdEstacaoNuloException;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.Bicicleta;
import br.ufal.ic.p2.bikeshare.modelo.bicicleta.EstadoBicicleta;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Estação com número fixo de vagas. Sabe responder sobre as próprias vagas e bicicletas:
 * quem precisa saber se há vaga pergunta à estação, em vez de fazer a conta fora dela.
 * Nunca aceita mais bicicletas do que a capacidade.
 */
public class Estacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nome;
    private final String endereco;
    private final int capacidade;
    /** Bicicletas fisicamente presentes (disponíveis ou em manutenção). */
    private final ArrayList<Bicicleta> bicicletas = new ArrayList<>();

    /**
     * Cria a estação validando, nesta ordem: nome, endereço e capacidade (inteiro positivo).
     *
     * @param capacidade texto do comando, convertido aqui
     * @throws BikeshareException com o erro do primeiro campo inválido
     */
    public Estacao(String id, String nome, String endereco, String capacidade) throws BikeshareException {
        this.id = Validador.obrigatorio(id, IdEstacaoNuloException::new);
        this.nome = Validador.obrigatorio(nome, NomeNuloException::new);
        this.endereco = Validador.obrigatorio(endereco, EnderecoNuloException::new);
        Validador.obrigatorio(capacidade, CapacidadeNulaException::new);
        this.capacidade = Validador.inteiro(capacidade, CapacidadeNaoNumericaException::new);
        if (this.capacidade <= 0) {
            throw new CapacidadeNaoPositivaException();
        }
    }

    public int getVagasLivres() {
        return capacidade - bicicletas.size();
    }

    public boolean temVaga() {
        return getVagasLivres() > 0;
    }

    /** Quantas bicicletas daqui podem ser retiradas agora. */
    public int contarDisponiveis(Configuracao config) {
        int total = 0;
        for (Bicicleta bicicleta : bicicletas) {
            if (bicicleta.estaDisponivel(config)) {
                total++;
            }
        }
        return total;
    }

    /** @throws BicicletaForaDaEstacaoException se a bicicleta não está aqui */
    public void validarPossui(Bicicleta bicicleta) throws BicicletaForaDaEstacaoException {
        if (!bicicletas.contains(bicicleta)) {
            throw new BicicletaForaDaEstacaoException();
        }
    }

    /** @throws EstacaoCheiaException se não há vaga para uma devolução */
    public void validarVagaParaDevolucao() throws EstacaoCheiaException {
        if (!temVaga()) {
            throw new EstacaoCheiaException();
        }
    }

    /** Cadastro de bicicleta nova, que entra disponível. */
    public void cadastrar(Bicicleta bicicleta) throws BikeshareException {
        if (!temVaga()) {
            throw new EstacaoSemVagasException();
        }
        estacionar(bicicleta, EstadoBicicleta.DISPONIVEL);
    }

    /** Recebe a bicicleta de uma devolução, já no estado em que ela vai ficar. */
    public void receberDevolucao(Bicicleta bicicleta, EstadoBicicleta estado) throws BikeshareException {
        validarVagaParaDevolucao();
        estacionar(bicicleta, estado);
    }

    private void estacionar(Bicicleta bicicleta, EstadoBicicleta estado) throws BikeshareException {
        bicicleta.estacionar(this, estado);
        bicicletas.add(bicicleta);
    }

    /** Tira a bicicleta da estação (retirada por usuário ou remoção do sistema). */
    public void liberar(Bicicleta bicicleta) throws BicicletaForaDaEstacaoException {
        validarPossui(bicicleta);
        bicicletas.remove(bicicleta);
    }

    /**
     * Tira a bicicleta do sistema a partir desta estação. Só sai quem está aqui e disponível:
     * uma bicicleta em manutenção precisa ter a manutenção concluída antes.
     *
     * @throws BikeshareException se a bicicleta não está nesta estação ou não está disponível
     */
    public void remover(Bicicleta bicicleta) throws BikeshareException {
        validarPossui(bicicleta);
        bicicleta.validarRemocao();
        bicicletas.remove(bicicleta);
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public int getCapacidade() { return capacidade; }
}
