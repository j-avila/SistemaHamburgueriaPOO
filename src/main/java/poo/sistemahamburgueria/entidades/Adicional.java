package poo.sistemahamburgueria.entidades;

/**
 /**
 * Representa um adicional que pode ser incluído em um {@link ItemPedido}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Adicional {
    private int id;
    private String nome;
    private double precoExtra;
 
    /**
     * Constrói um adicional com seu preço extra.
     *
     * @param id         identificador único
     * @param nome       nome do adicional
     * @param precoExtra valor cobrado além do produto base
     */
    public Adicional(int id, String nome, double precoExtra) {
        this.id         = id;
        this.nome       = nome;
        this.precoExtra = precoExtra;
    }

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

    public double getPrecoExtra() {
        return precoExtra;
    }

    public void setPrecoExtra(double precoExtra) {
        this.precoExtra = precoExtra;
    }

    @Override
    public String toString() {
        return "Adicional{" + "id=" + id + ", nome=" + nome + ", precoExtra=" + precoExtra + '}';
    }
    
    
}
