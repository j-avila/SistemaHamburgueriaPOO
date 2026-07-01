package poo.sistemahamburgueria.entidades;
import java.time.LocalDate;

/**
 * Modelo de saída do balanço mensal financeiro.
 *
 * <p>Separa-se de {@link Relatorio} pois carrega dados financeiros
 * (receita, custo, lucro, cancelamentos) enquanto {@link Relatorio}
 * carrega dados operacionais (pedidos, produtos mais vendidos).
 * São responsabilidades distintas com exibições distintas na view.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Balanco {
    
    private double receita;
    private double custo;
    private double lucro;
    private double totalRetido;
    private double totalDevolvido;
    private int qtdCancelamentos;
    private LocalDate dataInicio;
    private LocalDate dataFim;
 
    /**
     * Constrói um balanço com todos os dados financeiros do período.
     *
     * @param receita          total arrecadado com vendas concluídas
     * @param custo            total gasto com fornecedores no período
     * @param lucro            receita - custo
     * @param totalRetido      soma dos 35% retidos em cancelamentos
     * @param totalDevolvido   soma dos 65% devolvidos em cancelamentos
     * @param qtdCancelamentos quantidade de pedidos cancelados no período
     * @param dataInicio       início do período
     * @param dataFim          fim do período
     */
    public Balanco(double receita, double custo, double lucro,
                   double totalRetido, double totalDevolvido,
                   int qtdCancelamentos, LocalDate dataInicio, LocalDate dataFim) {
        this.receita          = receita;
        this.custo            = custo;
        this.lucro            = lucro;
        this.totalRetido      = totalRetido;
        this.totalDevolvido   = totalDevolvido;
        this.qtdCancelamentos = qtdCancelamentos;
        this.dataInicio       = dataInicio;
        this.dataFim          = dataFim;
    }

    public double getReceita() {
        return receita;
    }

    public void setReceita(double receita) {
        this.receita = receita;
    }

    public double getCusto() {
        return custo;
    }

    public void setCusto(double custo) {
        this.custo = custo;
    }

    public double getLucro() {
        return lucro;
    }

    public void setLucro(double lucro) {
        this.lucro = lucro;
    }

    public double getTotalRetido() {
        return totalRetido;
    }

    public void setTotalRetido(double totalRetido) {
        this.totalRetido = totalRetido;
    }

    public double getTotalDevolvido() {
        return totalDevolvido;
    }

    public void setTotalDevolvido(double totalDevolvido) {
        this.totalDevolvido = totalDevolvido;
    }

    public int getQtdCancelamentos() {
        return qtdCancelamentos;
    }

    public void setQtdCancelamentos(int qtdCancelamentos) {
        this.qtdCancelamentos = qtdCancelamentos;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    @Override
    public String toString() {
        return "Balanco{" + "receita=" + receita + ", custo=" + custo + ", lucro=" + lucro + ", totalRetido=" + totalRetido + ", totalDevolvido=" + totalDevolvido + ", qtdCancelamentos=" + qtdCancelamentos + ", dataInicio=" + dataInicio + ", dataFim=" + dataFim + '}';
    }
    
    
}
