package poo.sistemahamburgueria.entidades;

/**
 * Estados possíveis de um {@link Pedido} ao longo do seu ciclo de vida.
 *
 * <p>Fluxo normal: {@code AGUARDANDO → EM_PREPARO → PRONTO → ENTREGUE}
 * <br>Fluxo de cancelamento: qualquer estado → {@code CANCELADO}
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public enum StatusPedido {
    NA_FILA,
    EM_PREPARO,
    PRONTO,
    SAIU_ENTREGA,
    ENTREGUE,
    CANCELADO; 
}
