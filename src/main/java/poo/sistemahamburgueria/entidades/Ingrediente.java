package poo.sistemahamburgueria.entidades;


/**
 * Representa um ingrediente físico mantido no estoque da hamburgueria.
 * Utilizado para compor a receita dos Produtos e controlar a disponibilidade.
 * 
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */

public class Ingrediente {
    // atributos
    private int id;
    private String nome;
    private double qtdAtual;
    private double qtdMinima;
    private String unidadeMedida;

    /**
     * Construtor completo para inicialização de um ingrediente com parâmetros de estoque.
     *
     * @param id            O identificador numérico único do ingrediente.
     * @param nome          O nome do ingrediente.
     * @param qtdAtual      A quantidade total do item atualmente disponível no inventário.
     * @param qtdMinima     A quantidade de segurança necessária para evitar o desabastecimento.
     * @param unidadeMedida O padrão de mensuração do ingrediente (ex: "kg", "un", "g").
     */
    public Ingrediente(int id, String nome, double qtdAtual, double qtdMinima, String unidadeMedida) {
        this.id = id;
        this.nome = nome;
        this.qtdAtual = qtdAtual;
        this.qtdMinima = qtdMinima;
        this.unidadeMedida = unidadeMedida;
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

    public double getQtdAtual() {
        return qtdAtual;
    }

    public void setQtdAtual(double qtdAtual) {
        this.qtdAtual = qtdAtual;
    }

    public double getQtdMinima() {
        return qtdMinima;
    }

    public void setQtdMinima(double qtdMinima) {
        this.qtdMinima = qtdMinima;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    @Override
    public String toString() {
        return "Ingrediente{" + "id=" + id + ", nome=" + nome + ", qtdAtual=" + qtdAtual + ", qtdMinima=" + qtdMinima + ", unidadeMedida=" + unidadeMedida + '}';
    }
}
