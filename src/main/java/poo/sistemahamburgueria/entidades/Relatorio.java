package poo.sistemahamburgueria.entidades;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Modelo de saída de um relatório de vendas (diário ou mensal).
 *
 * <p>Carrega dados já calculados pelo {@code RelatoriosService}.
 * A view recebe este objeto pronto e apenas formata
 * a exibição no console.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Relatorio {
    /**
     * Lista de pedidos ordenada por data, excluindo cancelamentos.
     * Pronta para exibição sequencial.
     */
    private java.util.List<Pedido> pedidosPorData;
 
    /**
     * Mapa de produtos mais vendidos ordenado por quantidade decrescente.
     * {@code Map<Produto, Integer>} onde Integer é a quantidade total vendida.
     * Usa {@code Integer} (e não {@code int}) pois generics não aceitam primitivos.
     */
    private Map<Produto, Integer> produtosMaisVendidos;
 
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private int totalPedidos;
    private double totalArrecadado;
    private double ticketMedio;
 
    /**
     * Constrói um relatório com todos os dados já processados pelo service.
     *
     * @param pedidosPorData       pedidos ordenados por data
     * @param produtosMaisVendidos mapa produto → quantidade, ordenado decrescente
     * @param dataInicio           início do período
     * @param dataFim              fim do período
     * @param totalPedidos         quantidade de pedidos no período
     * @param totalArrecadado      receita total do período
     * @param ticketMedio          ticket médio (totalArrecadado / totalPedidos)
     */
    public Relatorio(java.util.List<Pedido> pedidosPorData, Map<Produto, Integer> produtosMaisVendidos, LocalDate dataInicio, LocalDate dataFim, int totalPedidos, double totalArrecadado, double ticketMedio) {
        this.pedidosPorData       = pedidosPorData;
        this.produtosMaisVendidos = produtosMaisVendidos;
        this.dataInicio           = dataInicio;
        this.dataFim              = dataFim;
        this.totalPedidos         = totalPedidos;
        this.totalArrecadado      = totalArrecadado;
        this.ticketMedio          = ticketMedio;
    }

    public List<Pedido> getPedidosPorData() {
        return pedidosPorData;
    }

    public Map<Produto, Integer> getProdutosMaisVendidos() {
        return produtosMaisVendidos;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public double getTotalArrecadado() {
        return totalArrecadado;
    }

    public double getTicketMedio() {
        return ticketMedio;
    }

    @Override
    public String toString() {
        return "Relatorio{" + "pedidosPorData=" + pedidosPorData + ", produtosMaisVendidos=" + produtosMaisVendidos + ", dataInicio=" + dataInicio + ", dataFim=" + dataFim + ", totalPedidos=" + totalPedidos + ", totalArrecadado=" + totalArrecadado + ", ticketMedio=" + ticketMedio + '}';
    }
    
    
}
