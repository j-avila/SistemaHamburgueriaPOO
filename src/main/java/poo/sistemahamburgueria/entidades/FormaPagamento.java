package poo.sistemahamburgueria.entidades;

/**
 * Formas de pagamento aceitas pela hamburgueria.
 *
 * <p>Armazenada em {@link Pedido} para constar no {@link Extrato}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public enum FormaPagamento {
    CARTAO_CREDITO,
    CARTAO_DEBITO,
    DINHEIRO,
    PIX; 
}
