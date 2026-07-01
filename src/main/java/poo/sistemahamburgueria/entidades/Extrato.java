package poo.sistemahamburgueria.entidades;
import java.time.LocalDate;

/**
 * Representa o extrato (recibo) gerado automaticamente para cada venda ou cancelamento.
 *
 * <p>Modelo de saída puro — carrega dados já calculados pelo {@code PedidoService}.
 *
 * <p>Em caso de cancelamento, {@code cancelado} será {@code true} e
 * {@code valorRetido} conterá os 35% retidos.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Extrato {
    
    private int id;
    private Pedido pedido;
    private double valorTotal;
    private double valorRetido;
    private double valorDevolvido;
    private LocalDate dataEmissao;
    private String nomeEmpresa;
    private boolean cancelado;
 
    /**
     * Constrói um extrato completo.
     *
     * @param id             identificador único
     * @param pedido         pedido ao qual este extrato se refere
     * @param valorTotal     valor total do pedido
     * @param valorRetido    valor retido em caso de cancelamento (0 se normal)
     * @param valorDevolvido valor devolvido ao cliente (0 se normal)
     * @param dataEmissao    data de emissão
     * @param nomeEmpresa    nome da hamburgueria para o recibo
     * @param cancelado      {@code true} se este extrato é de um cancelamento
     */
    public Extrato(int id, Pedido pedido, double valorTotal,
                   double valorRetido, double valorDevolvido,
                   LocalDate dataEmissao, String nomeEmpresa, boolean cancelado) {
        this.id             = id;
        this.pedido         = pedido;
        this.valorTotal     = valorTotal;
        this.valorRetido    = valorRetido;
        this.valorDevolvido = valorDevolvido;
        this.dataEmissao    = dataEmissao;
        this.nomeEmpresa    = nomeEmpresa;
        this.cancelado      = cancelado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public double getValorRetido() {
        return valorRetido;
    }

    public void setValorRetido(double valorRetido) {
        this.valorRetido = valorRetido;
    }

    public double getValorDevolvido() {
        return valorDevolvido;
    }

    public void setValorDevolvido(double valorDevolvido) {
        this.valorDevolvido = valorDevolvido;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDate dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public String getNomeEmpresa() {
        return nomeEmpresa;
    }

    public void setNomeEmpresa(String nomeEmpresa) {
        this.nomeEmpresa = nomeEmpresa;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }
    
    @Override
    public String toString() {
        if (cancelado) {
            return String.format(
                "Extrato[id=%d | CANCELAMENTO | pedido=%d | total=R$ %.2f"
                + " | retido=R$ %.2f (35%%) | devolvido=R$ %.2f | %s | %s]",
                id, pedido.getId(), valorTotal, valorRetido,
                valorDevolvido, dataEmissao, nomeEmpresa);
        }
        return String.format(
            "Extrato[id=%d | pedido=%d | total=R$ %.2f | %s | %s]",
            id, pedido.getId(), valorTotal, dataEmissao, nomeEmpresa);
    }
}
