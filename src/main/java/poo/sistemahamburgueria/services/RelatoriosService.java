package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
import poo.sistemahamburgueria.comparators.PedidoPorData;
 
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
 
/**
 * Serviço responsável pela geração e armazenamento de relatórios e balanços.
 *
 * <p>Depende de {@link PedidoService} para acesso ao histórico de pedidos
 * e extratos, e de {@link EstoqueService} para calcular os custos do período
 * no balanço mensal.
 *
 * <p>Persiste relatórios em {@value #ARQUIVO_RELATORIOS} e balanços em
 * {@value #ARQUIVO_BALANCOS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class RelatoriosService {
 
    private static final String ARQUIVO_RELATORIOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/relatorios.json";
    private static final String ARQUIVO_BALANCOS   = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/balancos.json";
 
    /** Histórico de relatórios gerados (diários e mensais). */
    private List<Relatorio> relatorios;
 
    /** Histórico de balanços mensais gerados. */
    private List<Balanco> balancos;
 
    private final PedidoService pedidoService;
    private final EstoqueService estoqueService;
 
    /**
     * Cria o serviço injetando as dependências necessárias.
     *
     * @param pedidoService  serviço de pedidos e extratos
     * @param estoqueService serviço de estoque para cálculo de custos
     */
    public RelatoriosService(PedidoService pedidoService, EstoqueService estoqueService) {
        this.relatorios = new ArrayList<>();
        this.balancos = new ArrayList<>();
        this.pedidoService = pedidoService;
        this.estoqueService = estoqueService;
    }
 
    
    // CRIAÇÃO DE RELATÓRIOS
 
    /**
     * Gera um relatório diário para a data informada.
     *
     * <p>Atende ao requisito: "Emitir Relatório De Vendas e Pedidos de um dia".
     *
     * @param data data do relatório
     * @return o {@link Relatorio} gerado e salvo no histórico
     */
    public Relatorio gerarDiario(LocalDate data) {
        List<Pedido> pedidosDia = pedidoService.buscarPorPeriodo(data, data);
        Map<Produto, Integer> maisVendidos = getProdutosMaisVendidos(pedidosDia);
 
        double totalArrecadado = calcularTotalArrecadado(pedidosDia);
        int totalPedidos = pedidosDia.size();
        double ticketMedio = totalPedidos > 0 ? totalArrecadado / totalPedidos : 0;
 
        List<Pedido> porData = new ArrayList<>(pedidosDia);
        porData.sort(new PedidoPorData());
 
        Relatorio rel = new Relatorio(porData, maisVendidos,
                data, data, totalPedidos, totalArrecadado, ticketMedio);
 
        relatorios.add(rel);
        salvar();
        return rel;
    }
 
    /**
     * Gera um relatório mensal para o mês e ano informados.
     *
     * <p>Atende ao requisito: "Emitir Relatório De Vendas e Pedidos de um mês".
     *
     * @param mes mês (1–12)
     * @param ano ano com 4 dígitos
     * @return o {@link Relatorio} gerado e salvo no histórico
     */
    public Relatorio gerarMensal(int mes, int ano) {
        LocalDate inicio = LocalDate.of(ano, mes, 1);
        LocalDate fim = inicio.withDayOfMonth(inicio.lengthOfMonth());
 
        List<Pedido> pedidosMes = pedidoService.buscarPorPeriodo(inicio, fim);
        Map<Produto, Integer> maisVendidos = getProdutosMaisVendidos(pedidosMes);
 
        double totalArrecadado = calcularTotalArrecadado(pedidosMes);
        int totalPedidos = pedidosMes.size();
        double ticketMedio = totalPedidos > 0 ? totalArrecadado / totalPedidos : 0;
 
        List<Pedido> porData = new ArrayList<>(pedidosMes);
        porData.sort(new PedidoPorData());
 
        Relatorio rel = new Relatorio(porData, maisVendidos,
                inicio, fim, totalPedidos, totalArrecadado, ticketMedio);
 
        relatorios.add(rel);
        salvar();
        return rel;
    }
 
    /**
     * Gera um balanço mensal cruzando receitas (extratos) com custos (estoque).
     *
     * <p>Atende ao requisito: "Gerar balanço mensal com estatísticas básicas de Pedidos".
     *
     * @param mes mês (1–12)
     * @param ano ano com 4 dígitos
     * @return o {@link Balanco} gerado e salvo no histórico
     */
    public Balanco gerarBalancoMensal(int mes, int ano) {
        LocalDate inicio = LocalDate.of(ano, mes, 1);
        LocalDate fim = inicio.withDayOfMonth(inicio.lengthOfMonth());
 
        List<Pedido> pedidosMes = pedidoService.buscarPorPeriodo(inicio, fim);
 
        double receita = calcularTotalArrecadado(pedidosMes);
        double custo = estoqueService.calcularCustosPeriodo(inicio, fim);
        double lucro = receita - custo;
 
        List<Pedido> cancelados = pedidosMes.stream()
                .filter(p -> p.getStatus() == StatusPedido.CANCELADO)
                .collect(Collectors.toList());
 
        double totalRetido = cancelados.stream()
                .mapToDouble(p -> p.calcularTotal() * 0.35).sum();
        double totalDevolvido = cancelados.stream()
                .mapToDouble(p -> p.calcularTotal() * 0.65).sum();
 
        Balanco balanco = new Balanco(receita, custo, lucro,
                totalRetido, totalDevolvido,
                cancelados.size(), inicio, fim);
 
        balancos.add(balanco);
        salvar();
        return balanco;
    }
 
  
    // ANÁLISE DE PRODUTOS MAIS VENDIDOS
 
    /**
     * Agrupa e ordena os produtos por quantidade vendida (decrescente).
     *
     * <p>Percorre todos os itens de cada pedido, acumula a quantidade
     * por produto, e retorna um {@link LinkedHashMap} já ordenado do
     * mais vendido para o menos vendido.
     *
     * @param pedidos lista de pedidos a analisar
     * @return mapa {@code Produto → quantidade vendida}, ordenado decrescentemente
     */
    public Map<Produto, Integer> getProdutosMaisVendidos(List<Pedido> pedidos) {
        Map<Produto, Integer> contagem = new HashMap<>();
 
        for (Pedido p : pedidos) {
            if (p.getStatus() == StatusPedido.CANCELADO) continue;
            for (ItemPedido item : p.getItens()) {
                contagem.merge(item.getProduto(), item.getQuantidade(), Integer::sum);
            }
        }
 
        return contagem.entrySet().stream()
                .sorted(Map.Entry.<Produto, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
    }
 

    // LISTAR HISTÓRICO
 
    /**
     * Retorna todos os relatórios gerados.
     *
     * @return cópia defensiva da lista de relatórios
     */
    public List<Relatorio> listarRelatorios() {
        return new ArrayList<>(relatorios);
    }
 
    /**
     * Retorna todos os balanços gerados.
     *
     * @return cópia defensiva da lista de balanços
     */
    public List<Balanco> listarBalancos() {
        return new ArrayList<>(balancos);
    }
 
 
    /**
     * Soma o total arrecadado de uma lista de pedidos, excluindo cancelados.
     *
     * @param pedidos lista de pedidos
     * @return total arrecadado
     */
    private double calcularTotalArrecadado(List<Pedido> pedidos) {
        return pedidos.stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .mapToDouble(Pedido::calcularTotal)
                .sum();
    }
 
 
    /** Salva relatórios e balanços em seus respectivos arquivos JSON. */
    public void salvar() {
        GerenciadorJson.salvar(relatorios, ARQUIVO_RELATORIOS);
        GerenciadorJson.salvar(balancos, ARQUIVO_BALANCOS);
    }
 
    /**
     * Carrega relatórios e balanços dos arquivos JSON.
     */
    public void carregar() {
        Type tipoRel = new TypeToken<List<Relatorio>>() {}.getType();
        Type tipoBal = new TypeToken<List<Balanco>>() {}.getType();
 
        List<Relatorio> relCarregados = GerenciadorJson.carregar(ARQUIVO_RELATORIOS, tipoRel);
        List<Balanco> balCarregados = GerenciadorJson.carregar(ARQUIVO_BALANCOS, tipoBal);
 
        if (relCarregados != null) this.relatorios = relCarregados;
        if (balCarregados != null) this.balancos = balCarregados;
    }
}