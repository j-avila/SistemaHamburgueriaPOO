package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.exceptions.EstoqueInsuficienteException;
import poo.sistemahamburgueria.exceptions.IngredienteNaoEncontradoException;
import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
 
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
 
/**
 * Serviço responsável pelo controle de estoque de ingredientes.
 *
 * <p>Gerencia duas coleções distintas:
 * <ul>
 *   <li>{@link #ingredientes} — estado atual do estoque.</li>
 *   <li>{@link #recebimentos} — histórico de entradas de mercadoria,
 *       utilizado para calcular custos por período.</li>
 * </ul>
 *
 * <p>Persiste em dois arquivos separados:
 * {@value #ARQUIVO_INGREDIENTES} e {@value #ARQUIVO_RECEBIMENTOS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class EstoqueService {
 
    private static final String ARQUIVO_INGREDIENTES = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/ingredientes.json";
    private static final String ARQUIVO_RECEBIMENTOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/recebimentos.json";
 
    /** Lista de ingredientes com suas quantidades atuais. */
    private List<Ingrediente> ingredientes;
 
    /** Histórico de recebimentos de fornecedores. */
    private List<Recebimento> recebimentos;
 
    /** Contador de IDs para {@link Recebimento}. */
    private int proximoIdRecebimento;
 
    /**
     * Inicializa o serviço com listas vazias.
     * Dados reais são carregados via {@link #carregar()}.
     */
    public EstoqueService() {
        this.ingredientes = new ArrayList<>();
        this.recebimentos = new ArrayList<>();
        this.proximoIdRecebimento = 1;
    }
 
    // verificação

    /**
     * Retorna a lista completa de ingredientes no estoque.
     *
     * @return cópia da lista de ingredientes
     */
    public List<Ingrediente> verificarEstoque() {
        return new ArrayList<>(ingredientes);
    }
 
    /**
     * Busca um ingrediente pelo {@code id}.
     *
     * @param id identificador do ingrediente
     * @return o ingrediente encontrado, ou {@code null}
     */
    public Ingrediente buscarIngrediente(int id) {
        for (Ingrediente ing : ingredientes) {
            if (ing.getId() == id) return ing;
        }
        return null;
    }
 
    /**
     * Verifica se há estoque suficiente para atender todos os itens de um pedido.
     *
     * <p>Percorre cada {@link ItemPedido} do pedido, acumula a quantidade
     * necessária de cada ingrediente e compara com o estoque atual.
     * Usado pelo {@link PedidoService} antes de confirmar um pedido.
     *
     * @param pedido pedido a verificar
     * @return {@code true} se todos os ingredientes têm quantidade suficiente
     */
    public boolean temEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            for (Ingrediente ingProduto : item.getProduto().getIngredientes()) {
                Ingrediente ingEstoque = buscarIngrediente(ingProduto.getId());
                if (ingEstoque == null){ 
                    return false;
                }
                if (ingEstoque.getQtdAtual() < item.getQuantidade()){ 
                    return false;
                }
            }
        }
        return true;
    }
 
    /**
     * Retorna os ingredientes cujo nível está igual ou abaixo da quantidade mínima.
     * Destinado ao administrador para disparo de alertas de reposição.
     *
     * @return lista de ingredientes em alerta
     */
    public List<Ingrediente> emitirAlertas() {
        return ingredientes.stream().filter(ing -> ing.getQtdAtual() <= ing.getQtdMinima()).collect(Collectors.toList());
    }
 
    // atualilzação
 
    /**
     * Baixa do estoque os ingredientes consumidos por um pedido.
     *
     * <p>Chamado internamente pelo {@link PedidoService} após confirmar
     * que há estoque suficiente via {@link #temEstoque(Pedido)}.
     *
     * @param pedido pedido cujos ingredientes devem ser baixados
     * @throws EstoqueInsuficienteException se algum ingrediente ficar negativo
     *         (situação de bug — {@link #temEstoque} deveria ter impedido)
     */
    public void atualizarAposPedido(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            for (Ingrediente ingProduto : item.getProduto().getIngredientes()) {
                Ingrediente ingEstoque = buscarIngrediente(ingProduto.getId());
                if (ingEstoque == null) {
                    throw new IngredienteNaoEncontradoException(
                            "Ingrediente não encontrado no estoque: " + ingProduto.getNome());
                }
                double novaQtd = ingEstoque.getQtdAtual() - item.getQuantidade();
                if (novaQtd < 0) {
                    throw new EstoqueInsuficienteException(
                            "Estoque insuficiente para: " + ingEstoque.getNome());
                }
                ingEstoque.setQtdAtual(novaQtd);
            }
        }
        salvar();
    }
 
    /**
     * Devolve ao estoque os ingredientes de um pedido cancelado.
     * Contrapartida de {@link #atualizarAposPedido(Pedido)}.
     *
     * @param pedido pedido cancelado cujos ingredientes devem ser repostos
     */
    public void devolverIngredientes(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            for (Ingrediente ingProduto : item.getProduto().getIngredientes()) {
                Ingrediente ingEstoque = buscarIngrediente(ingProduto.getId());
                if (ingEstoque != null) {
                    ingEstoque.setQtdAtual(ingEstoque.getQtdAtual() + item.getQuantidade());
                }
            }
        }
        salvar();
    }
 
    /**
     * Registra o recebimento de mercadoria de um fornecedor.
     *
     * <p>Incrementa a quantidade atual do ingrediente e cria um
     * {@link Recebimento} no histórico para fins de cálculo de custos.
     *
     * @param ingredienteId id do ingrediente recebido
     * @param quantidade    quantidade recebida
     * @param custoTotal    valor total pago ao fornecedor
     * @return {@code true} se registrado; {@code false} se ingrediente não encontrado
     * @throws IngredienteNaoEncontradoException se o id não existir
     */
    public boolean receberFornecedor(int ingredienteId, double quantidade, double custoTotal) {
        Ingrediente ing = buscarIngrediente(ingredienteId);
        if (ing == null) {
            throw new IngredienteNaoEncontradoException(
                    "Ingrediente com id " + ingredienteId + " não encontrado.");
        }
 
        ing.setQtdAtual(ing.getQtdAtual() + quantidade);
 
        Recebimento rec = new Recebimento(proximoIdRecebimento, ing, quantidade, custoTotal, LocalDate.now());
        recebimentos.add(rec);
        proximoIdRecebimento++;
 
        salvar();
        return true;
    }
    
    // custos
 
    /**
     * Calcula o custo total de mercadorias recebidas em um período.
     * Utilizado por {@link RelatoriosService} para compor o balanço mensal.
     *
     * @param inicio data de início do período (inclusive)
     * @param fim    data de fim do período (inclusive)
     * @return soma dos custos de todos os recebimentos no período
     */
    public double calcularCustosPeriodo(LocalDate inicio, LocalDate fim) {
        return recebimentos.stream()
                .filter(r -> !r.getData().isBefore(inicio) && !r.getData().isAfter(fim)).mapToDouble(Recebimento::getCustoTotal).sum();
    }
 

    /**
     * Salva ingredientes e recebimentos em seus respectivos arquivos JSON.
     */
    public void salvar() {
        GerenciadorJson.salvar(ingredientes, ARQUIVO_INGREDIENTES);
        GerenciadorJson.salvar(recebimentos, ARQUIVO_RECEBIMENTOS);
    }
 
    /**
     * Carrega ingredientes e recebimentos dos arquivos JSON.
     * Recalcula {@link #proximoIdRecebimento} com base no maior id existente.
     */
    public void carregar() {
        Type tipoIng = new TypeToken<List<Ingrediente>>() {}.getType();
        Type tipoRec = new TypeToken<List<Recebimento>>() {}.getType();
 
        List<Ingrediente> ingsCarregados = GerenciadorJson.carregar(ARQUIVO_INGREDIENTES, tipoIng);
        List<Recebimento> recsCarregados = GerenciadorJson.carregar(ARQUIVO_RECEBIMENTOS, tipoRec);
 
        if (ingsCarregados != null) this.ingredientes = ingsCarregados;
        if (recsCarregados != null) {
            this.recebimentos = recsCarregados;
            this.proximoIdRecebimento = recebimentos.stream()
                    .mapToInt(Recebimento::getId)
                    .max().orElse(0) + 1;
        }
    }
}