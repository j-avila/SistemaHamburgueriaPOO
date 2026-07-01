package poo.sistemahamburgueria.exceptions;

/**
 * Lançada quando uma operação exige estoque de um ingrediente
 * e a quantidade disponível é insuficiente.
 *
 * <p>Estende {@link RuntimeException} (unchecked) para não obrigar
 * {@code try-catch} em toda cadeia de chamada — apenas a camada
 * que sabe como reagir precisa capturá-la.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class EstoqueInsuficienteException extends RuntimeException {
 
    /**
     * @param mensagem descrição do ingrediente em falta
     */
    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}