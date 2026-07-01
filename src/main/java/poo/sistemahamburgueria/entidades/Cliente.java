package poo.sistemahamburgueria.entidades;
import java.time.LocalDate;

/**
 ** Representa um cliente da hamburgueria.
 *
 * <p>Armazena dados cadastrais e o identificador/data do último pedido
 * realizado. O endereço em {@link #endereco}
 * é o endereço padrão de entrega — o {@link Pedido} possui seu próprio
 * {@code enderecoEntrega} que pode diferir deste.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Cliente {
    
    private int id;
    private String nome;
    private String telefone;
    private Endereco endereco; 
    /**
     * Id do último pedido realizado.
     * Valor {@code -1} indica que o cliente nunca fez um pedido.
     */
    private int ultimoPedidoId;
    /** Data do último pedido, ou {@code null} se nunca realizou um. */
    private LocalDate ultimaDataPedido;
 
    /**
     * Constrói um novo cliente. {@code ultimoPedidoId} inicia em {@code -1}
     * (sem pedidos) e {@code ultimaDataPedido} inicia como {@code null}.
     *
     * @param id       identificador único gerado pelo {@code ClienteService}
     * @param nome     nome completo
     * @param telefone número de contato
     * @param endereco endereço padrão de entrega
     */
    public Cliente(int id, String nome, String telefone, Endereco endereco) {
        this.id               = id;
        this.nome             = nome;
        this.telefone         = telefone;
        this.endereco         = endereco;
        this.ultimoPedidoId   = -1;
        this.ultimaDataPedido = null;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public int getUltimoPedidoId() {
        return ultimoPedidoId;
    }

    public void setUltimoPedidoId(int ultimoPedidoId) {
        this.ultimoPedidoId = ultimoPedidoId;
    }

    public LocalDate getUltimaDataPedido() {
        return ultimaDataPedido;
    }

    public void setUltimaDataPedido(LocalDate ultimaDataPedido) {
        this.ultimaDataPedido = ultimaDataPedido;
    }

    @Override
    public String toString() {
        return "Cliente{" + "id=" + id + ", nome=" + nome + ", telefone=" + telefone + ", endereco=" + endereco + ", ultimoPedidoId=" + ultimoPedidoId + ", ultimaDataPedido=" + ultimaDataPedido + '}';
    }
    
    
}
