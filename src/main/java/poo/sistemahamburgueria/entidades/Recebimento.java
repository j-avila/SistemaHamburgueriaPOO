package poo.sistemahamburgueria.entidades;
import java.time.LocalDate;

/**
 * Registra uma entrada de mercadoria de fornecedor no estoque.
 *
 * <p>Compõe o histórico do {@code EstoqueService}, permitindo calcular
 * os custos totais de um período para o balanço mensal.
 * Criado em {@code EstoqueService.receberFornecedor()}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Recebimento {
    private int id;
    private Ingrediente ingrediente;
    private double quantidade;
    private double custoTotal;
    private LocalDate data;
 
    /**
     * Constrói um registro de recebimento de fornecedor.
     *
     * @param id          identificador único
     * @param ingrediente ingrediente recebido
     * @param quantidade  quantidade recebida
     * @param custoTotal  valor total pago ao fornecedor
     * @param data        data do recebimento
     */
    public Recebimento(int id, Ingrediente ingrediente, double quantidade,
                       double custoTotal, LocalDate data) {
        this.id          = id;
        this.ingrediente = ingrediente;
        this.quantidade  = quantidade;
        this.custoTotal  = custoTotal;
        this.data        = data;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public double getCustoTotal() {
        return custoTotal;
    }

    public void setCustoTotal(double custoTotal) {
        this.custoTotal = custoTotal;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Recebimento{" + "id=" + id + ", ingrediente=" + ingrediente.getNome() + ", quantidade=" + quantidade + ", custoTotal=" + custoTotal + ", data=" + data + '}';
    }
       
}
