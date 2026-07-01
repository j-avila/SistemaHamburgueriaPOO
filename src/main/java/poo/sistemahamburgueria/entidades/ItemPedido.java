package poo.sistemahamburgueria.entidades;

import java.util.ArrayList;
import java.util.List;
 
/**
 * Representa um item individual dentro de um {@link Pedido}.
 *
 * <p>Associa um {@link Produto} a uma quantidade e, opcionalmente,
 * a uma lista de {@link Adicional}.
 *
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */

public class ItemPedido {
    private Produto produto;
    private int quantidade;
    private List<Adicional> adicionais;
 
    /**
     * Constrói um item de pedido sem adicionais.
     *
     * @param produto    produto escolhido
     * @param quantidade quantidade solicitada
     */
    public ItemPedido(Produto produto, int quantidade) {
        this.produto    = produto;
        this.quantidade = quantidade;
        this.adicionais = new ArrayList<>();
    }
 
    /**
     * Constrói um item de pedido com adicionais.
     *
     * @param produto    produto escolhido
     * @param quantidade quantidade solicitada
     * @param adicionais adicionais selecionados
     */
    public ItemPedido(Produto produto, int quantidade, List<Adicional> adicionais) {
        this.produto    = produto;
        this.quantidade = quantidade;
        this.adicionais = adicionais != null ? adicionais : new ArrayList<>();
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public List<Adicional> getAdicionais() {
        return new ArrayList<>(adicionais);
    }

    public void setAdicionais(List<Adicional> adicionais) {
        this.adicionais = adicionais;
    }
    
    /**
     * Calcula o subtotal deste item: (valor do produto + soma dos adicionais) × quantidade.
     *
     * <p>Pertence ao model pois usa exclusivamente dados do próprio objeto,
     * sem acessar repositories, services ou qualquer camada externa.
     *
     * @return subtotal em reais
     */
    public double calcularSubtotal() {
        double total = produto.getValor() * quantidade;
        for (Adicional a : adicionais) {
            total += a.getPrecoExtra() * quantidade;
        }
        return total;
    }

    @Override
    public String toString() {
        return "ItemPedido{" + "produto=" + produto.getNome() + ", quantidade=" + quantidade + ", adicionais=" + adicionais + '}';
    }
    
}
