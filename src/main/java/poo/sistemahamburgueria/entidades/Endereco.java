package poo.sistemahamburgueria.entidades;

/**
 * Representa um endereço de entrega ou cadastro.
 *
 * <p>Usada como composição tanto em {@link Cliente} (endereço padrão)
 * quanto em {@link Pedido} (endereço real de entrega do pedido),
 * pois o cliente pode pedir para um local diferente do cadastrado.
 * 
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Endereco {
    
    private String logradouro;
    private String numero;
    private String bairro;
    private String complemento;
    
    
    /**
     * Construtor completo para inicializar um endereço.
     *
     * @param logradouro  O nome da rua, avenida, praça, etc.
     * @param numero      O número da residência ou estabelecimento.
     * @param bairro      O bairro correspondente.
     * @param complemento O complemento do endereço
     */
    public Endereco(String logradouro, String numero, String bairro, String complemento) {
        this.logradouro = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.complemento = complemento;
    }
    
    
    //getters e setters
    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }
    

    @Override
    public String toString() {
        return "Endereco{" + "logradouro=" + logradouro + ", numero=" + numero + ", bairro=" + bairro + '}';
    }
    
    
    
}
