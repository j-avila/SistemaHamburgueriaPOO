package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.exceptions.IngredienteNaoEncontradoException;
import poo.sistemahamburgueria.entidades.Ingrediente;
import poo.sistemahamburgueria.entidades.Produto;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
 
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
 
/**
 * Serviço responsável pelo gerenciamento do cardápio de {@link Produto}s.
 *
 * <p>Depende de {@link EstoqueService} para validar se os ingredientes
 * informados no cadastro de um produto existem no estoque antes de
 * criar a associação.
 *
 * <p>Persiste em {@value #ARQUIVO_PRODUTOS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class ProdutosService {
 
    private static final String ARQUIVO_PRODUTOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/produtos.json";
 
    private List<Produto> produtos;
    private int proximoId;
 
    /** Necessário para validar ingredientes ao incluir/editar produtos. */
    private final EstoqueService estoqueService;
 
    /**
     * Cria o serviço injetando a dependência do estoque.
     *
     * @param estoqueService serviço de estoque para validação de ingredientes
     */
    public ProdutosService(EstoqueService estoqueService) {
        this.produtos = new ArrayList<>();
        this.proximoId = 1;
        this.estoqueService = estoqueService;
    }
 

    // CRUD
 
    /**
     * Cadastra um novo produto no cardápio.
     *
     * <p>Valida cada id de ingrediente informado consultando
     * {@link EstoqueService#buscarIngrediente(int)} antes de criar o produto.
     *
     * @param descricao       descrição detalhada do lanche
     * @param nome            nome do lanche
     * @param valor           preço em reais
     * @param idsIngredientes ids dos ingredientes que compõem o produto
     * @return o produto criado
     * @throws IngredienteNaoEncontradoException se algum id não existir no estoque
     */
    public Produto incluir(String descricao, String nome, double valor, List<Integer> idsIngredientes) {
        List<Ingrediente> ingredientes = checarIngredientes(idsIngredientes);
        Produto novo = new Produto(proximoId, nome, descricao, valor, ingredientes);
        produtos.add(novo);
        proximoId++;
        salvar();
        return novo;
    }
 
    /**
     * Remove um produto do cardápio pelo {@code id}.
     *
     * @param id identificador do produto
     * @return {@code true} se removido; {@code false} se não encontrado
     */
    public boolean remover(int id) {
        Produto produto = buscar(id);
        if (produto == null) return false;
        produtos.remove(produto);
        salvar();
        return true;
    }
 
    /**
     * Atualiza descrição e valor de um produto.
     *
     * @param id        identificador do produto
     * @param descricao nova descrição
     * @param valor     novo valor
     * @return {@code true} se editado; {@code false} se não encontrado
     */
    public boolean editar(int id, String descricao, double valor) {
        Produto produto = buscar(id);
        if (produto == null) return false;
 
        produto.setDescricao(descricao);
        produto.setValor(valor);
 
        salvar();
        return true;
    }
 
    
    // BUSCAR 
    
    /**
     * Busca um produto pelo {@code id}.
     *
     * @param id identificador
     * @return o produto encontrado, ou {@code null}
     */
    public Produto buscar(int id) {
        for (Produto p : produtos) {
            if (p.getId() == id) return p;
        }
        return null;
    }
 
    /**
     * Retorna todos os produtos do cardápio.
     *
     * @return cópia defensiva da lista
     */
    public List<Produto> listarCardapio() {
        return new ArrayList<>(produtos);
    }
 
    // Checagem ingredientes
 
    /**
     * Converte uma lista de ids em objetos {@link Ingrediente} reais,
     * validando cada id no estoque antes de incluir.
     *
     * @param ids lista de ids de ingredientes
     * @return lista de objetos Ingrediente correspondentes
     * @throws IngredienteNaoEncontradoException se algum id não existir
     */
    private List<Ingrediente> checarIngredientes(List<Integer> ids) {
        List<Ingrediente> resultado = new ArrayList<>();
        for (int id : ids) {
            Ingrediente ing = estoqueService.buscarIngrediente(id);
            if (ing == null) {
                throw new IngredienteNaoEncontradoException(
                        "Ingrediente com id " + id + " não existe no estoque.");
            }
            resultado.add(ing);
        }
        return resultado;
    }
 
 
    /** Salva o cardápio em {@value #ARQUIVO_PRODUTOS}. */
    public void salvar() {
        GerenciadorJson.salvar(produtos, ARQUIVO_PRODUTOS);
    }
 
    /**
     * Carrega o cardápio de {@value #ARQUIVO_PRODUTOS}.
     * Recalcula {@link #proximoId} com base no maior id existente.
     */
    public void carregar() {
        Type tipo = new TypeToken<List<Produto>>() {}.getType();
        List<Produto> carregados = GerenciadorJson.carregar(ARQUIVO_PRODUTOS, tipo);
 
        if (carregados != null) {
            this.produtos = carregados;
            this.proximoId = produtos.stream().mapToInt(Produto::getId).max().orElse(0) + 1;
        }
    }
}