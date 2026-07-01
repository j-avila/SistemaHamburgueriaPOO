package poo.sistemahamburgueria.entidades;
import java.util.ArrayList;
import java.util.List;

/**
  * Representa um produto (lanche) do cardápio da hamburgueria.
 *
 * <p>Demonstra duas estratégias de variável de classe para contar instâncias
 *
 * <ul>
 *   <li><b>Estratégia A</b> — {@code private static contadorProdutoI} com encapsulamento
 *       completo via {@link #getContadorProdutoI()} e {@link #setContadorProdutoI(int)}.</li>
 *   <li><b>Estratégia B</b> — {@code protected static contadorProdutoII} com acesso
 *       direto por subclasses (sem getter obrigatório).</li>
 * </ul>
 *
 * author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Produto {
    
    /** Contador privado — acesso somente via {@link #getContadorProdutoI()} e {@link #setContadorProdutoI(int)}. */
    private static int contadorProdutoI = 0;
    /** Contador protegido — subclasses podem acessar diretamente com {@code countP2++}. */
    protected static int contadorProdutoII = 0;
    private int id;
    private String nome;
    private String descricao;
    private double valor;
    /** Lista de ingredientes que compõem o produto — agregação com {@link Ingrediente}. */
    private List<Ingrediente> ingredientes;

    public Produto(int id, String nome, String descricao, double valor, List<Ingrediente> ingredientes) {
        contadorProdutoI++;
        contadorProdutoII++;
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.ingredientes = ingredientes != null ? ingredientes : new ArrayList<>();
    }

    public static int getContadorProdutoI() {
        return contadorProdutoI;
    }

    public static void setContadorProdutoI(int contadorProdutoI) {
        Produto.contadorProdutoI = contadorProdutoI;
    }

    public static int getContadorProdutoII() {
        return contadorProdutoII;
    }

    public static void setContadorProdutoII(int contadorProdutoII) {
        Produto.contadorProdutoII = contadorProdutoII;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public List<Ingrediente> getIngredientes() {
        return new ArrayList<>(ingredientes);
    }

    public void setIngredientes(List<Ingrediente> ingredientes) {
        this.ingredientes = ingredientes;
    }

    @Override
    public String toString() {
        return "Produto{" + "id=" + id + ",nome=" + nome + ", descricao=" + descricao + ", valor=" + valor + ", ingredientes=" + ingredientes + '}';
    }
}
