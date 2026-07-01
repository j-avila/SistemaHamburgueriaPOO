
package poo.sistemahamburgueria.entidades;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */

/**
 * Representa um motoqueiro responsável por realizar as entregas do sistema.
 */
public class Motoqueiro {
    //atributos
    private int id;
    private String nome;
    private String telefone;
    private List<String> bairros;
    
     /**
     * Indica se o motoqueiro está disponível para uma nova entrega.
     * Inicia como {@code true}; torna-se {@code false} quando alocado.
     */
    private boolean disponivel;

    
    /**
     * Construtor completo para a inicialização de um motoqueiro.
     *
     * @param id         O identificador numérico único do motoqueiro no sistema.
     * @param nome       O nome do entregador.
     * @param telefone   O número de telefone para contato com o motoqueiro.
     * @param bairros    A lista contendo os nomes dos bairros que compõem a região que ele atende.
     */
    public Motoqueiro(int id, String nome, String telefone, List<String> bairros) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.bairros = bairros;
    }
    
    //getters e setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public List<String> getBairros() {
        return new ArrayList<>(bairros); 
    }

    public void setBairros(List<String> bairros) {
        this.bairros = bairros;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    /**
     * Verifica se este motoqueiro atende o bairro informado.
     * Utilizado pelo {@code EntregaService} para alocar o motoqueiro correto.
     *
     * @param bairro nome do bairro a verificar
     * @return {@code true} se o bairro está na lista de cobertura
     */
    public boolean atendeBairro(String bairro) {
        for (String b : bairros) {
            if (b.equalsIgnoreCase(bairro)) {
                return true;
            }
        }     
        return false;
    }
   
    @Override
    public String toString() {
        return "Motoqueiro{" + "id=" + id + ", nome=" + nome + ", telefone=" + telefone + ", bairros=" + bairros + ", disponivel=" + disponivel + '}';
    }
    
    
    
}
