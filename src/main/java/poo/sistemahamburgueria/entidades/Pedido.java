package poo.sistemahamburgueria.entidades;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um pedido realizado por um {@link Cliente}.
 *
 * <p>Possui composição com {@link ItemPedido} e {@link Endereco}
 * (endereço de entrega específico deste pedido, que pode diferir
 * do endereço cadastrado do cliente).
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Pedido {
    private int id;
    private Cliente cliente;
    private List<ItemPedido> itens;
 
    /** Endereço real de entrega deste pedido — pode diferir do endereço do cliente. */
    private Endereco enderecoEntrega;
 
    private FormaPagamento formaPagamento;
    private LocalDate dataPedido;
    private LocalTime horarioPedido;
    private StatusPedido status;
 
    /**
     * Constrói um pedido completo.
     *
     * @param id              identificador único gerado pelo {@code PedidoService}
     * @param cliente         cliente que realizou o pedido
     * @param itens           itens do pedido
     * @param enderecoEntrega endereço de entrega específico deste pedido
     * @param formaPagamento  forma de pagamento escolhida
     * @param dataPedido      data de criação
     * @param horarioPedido   horário de criação
     * @param status          status inicial (normalmente {@link StatusPedido#NA_FILA})
     */
    public Pedido(int id, Cliente cliente, List<ItemPedido> itens,
                  Endereco enderecoEntrega, FormaPagamento formaPagamento,
                  LocalDate dataPedido, LocalTime horarioPedido, StatusPedido status) {
        this.id              = id;
        this.cliente         = cliente;
        this.itens           = itens != null ? itens : new ArrayList<>();
        this.enderecoEntrega = enderecoEntrega;
        this.formaPagamento  = formaPagamento;
        this.dataPedido      = dataPedido;
        this.horarioPedido   = horarioPedido;
        this.status          = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public void setEnderecoEntrega(Endereco enderecoEntrega) {
        this.enderecoEntrega = enderecoEntrega;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public LocalTime getHorarioPedido() {
        return horarioPedido;
    }

    public void setHorarioPedido(LocalTime horarioPedido) {
        this.horarioPedido = horarioPedido;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    /**
     * Calcula o valor total do pedido somando os subtotais de todos os itens.
     *
     * <p>Delega para {@link ItemPedido#calcularSubtotal()} de cada item —
     * nenhum acesso a camadas externas, apenas dados próprios do objeto.
     *
     * @return total em reais
     */
    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.calcularSubtotal();
        }
        return total;
    }
    
    @Override
    public String toString() {
        return "Pedido{" + "id=" + id + ", cliente=" + cliente.getNome() + ", itens=" + itens + ",total=" + calcularTotal() + ", enderecoEntrega=" + enderecoEntrega + ", formaPagamento=" + formaPagamento + ", dataPedido=" + dataPedido + ", horarioPedido=" + horarioPedido + ", status=" + status + '}';
    }
    
    
}
