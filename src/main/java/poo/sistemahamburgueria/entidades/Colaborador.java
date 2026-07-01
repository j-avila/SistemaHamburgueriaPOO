package poo.sistemahamburgueria.entidades;

/**
 * Representa um colaborador (funcionário) da hamburgueria.
 *
 * <p>Estende {@link Usuario} adicionando o atributo {@code cargo}
 * (ex: "atendente", "cozinheiro", "caixa").
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Colaborador extends Usuario {
    //atributos
     private String cargo;
 
    /**
     * Cria um colaborador delegando os atributos comuns para {@link Usuario}.
     *
     * @param id    identificador único
     * @param login login de acesso
     * @param senha senha de acesso
     * @param nome  nome completo
     * @param cpf   CPF
     * @param cargo função na hamburgueria
     */
    public Colaborador(int id, String login, String senha,
                       String nome, String cpf, String cargo) {
        super(id, login, senha, nome, cpf);
        this.cargo = cargo;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    @Override
    public String toString() {
        return "Colaborador{" + super.toString() + "cargo=" + cargo + '}';
    }
    
    
    
}
