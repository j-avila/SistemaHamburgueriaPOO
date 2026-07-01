package poo.sistemahamburgueria.exceptions;

/**
 * Lançada quando uma operação resultaria em menos de 5 motoqueiros
 * ativos no sistema, violando a regra de negócio do enunciado.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MotoqueirosInsuficientesException extends RuntimeException {
 
    /**
     * @param mensagem descrição do erro com quantidade atual
     */
    public MotoqueirosInsuficientesException(String mensagem) {
        super(mensagem);
    }
}