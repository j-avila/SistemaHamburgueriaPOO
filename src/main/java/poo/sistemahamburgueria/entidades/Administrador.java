package poo.sistemahamburgueria.entidades;

/**
 * Representa o administrador do sistema.
 *
 * <p>Não possui atributos próprios além dos herdados de {@link Usuario}.
 * Sua existência como classe distinta permite ao {@code AutenticacaoService}
 * distinguir o tipo via {@code instanceof} e exibir o menu correto.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Administrador extends Usuario {
    /**
     * Cria um administrador delegando todos os atributos para {@link Usuario}.
     *
     * @param id    identificador único
     * @param login login de acesso
     * @param senha senha de acesso
     * @param nome  nome completo
     * @param cpf   CPF
     */
    public Administrador(int id, String login, String senha, String nome, String cpf) {
        super(id, login, senha, nome, cpf);
    }
    
    @Override
    public String toString() {
        return "Administrador[" + super.toString() + "]";
    }
}
