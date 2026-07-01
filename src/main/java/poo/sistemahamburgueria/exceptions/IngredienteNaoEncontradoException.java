package poo.sistemahamburgueria.exceptions;

/**
 * Lançada quando um ingrediente solicitado pelo seu {@code id}
 * não existe no estoque do sistema.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class IngredienteNaoEncontradoException extends RuntimeException {
 
    /**
     * @param mensagem descrição do erro, incluindo o id não encontrado
     */
    public IngredienteNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
 