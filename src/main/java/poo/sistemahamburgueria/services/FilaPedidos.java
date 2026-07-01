package poo.sistemahamburgueria.services;

import poo.sistemahamburgueria.entidades.Pedido;
import java.util.LinkedList;
 
/**
 * Fila FIFO para gerenciamento de {@link Pedido}s aguardando estação de preparo.
 *
 * <p>Encapsula uma {@link LinkedList} que implementa {@link java.util.Queue}.
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class FilaPedidos {
 
    /**
     * Estrutura interna de fila. {@link LinkedList} implementa
     * {@link java.util.Queue}, fornecendo {@code offer()}, {@code poll()}
     * e {@code peek()} nativamente.
     */
    private final LinkedList<Pedido> fila;
 
    /**
     * Inicializa a fila vazia.
     */
    public FilaPedidos() {
        this.fila = new LinkedList<>();
    }
 
    /**
     * Adiciona um pedido ao fim da fila.
     *
     * @param pedido pedido a enfileirar
     */
    public void enqueue(Pedido pedido) {
        fila.offer(pedido);
    }
 
    /**
     * Remove e retorna o primeiro pedido da fila (FIFO).
     *
     * @return o pedido mais antigo, ou {@code null} se a fila estiver vazia
     */
    public Pedido dequeue() {
        return fila.poll();
    }
 
    /**
     * Retorna o primeiro pedido sem removê-lo da fila.
     *
     * @return o pedido mais antigo, ou {@code null} se a fila estiver vazia
     */
    public Pedido peek() {
        return fila.peek();
    }
 
    /**
     * Verifica se a fila está vazia.
     *
     * @return {@code true} se não há pedidos aguardando
     */
    public boolean isEmpty() {
        return fila.isEmpty();
    }
 
    /**
     * Retorna a quantidade de pedidos na fila.
     *
     * @return tamanho atual da fila
     */
    public int tamanho() {
        return fila.size();
    }

    @Override
    public String toString() {
        return "FilaPedidos{" + "fila=" + fila + '}';
    }
    
    
}