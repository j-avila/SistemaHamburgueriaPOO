package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.RelatoriosService;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
 
/**
 * View responsável pela geração e exibição de relatórios e balanços.
 *
 * <p>Acesso restrito ao administrador — a verificação é feita no
 * {@link MenuPrincipal} antes de chamar {@link #abrir(Usuario)}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuRelatorios {
 
    private final Scanner scanner;
    private final RelatoriosService relatoriosService;
 
    /**
     * @param scanner            scanner compartilhado
     * @param relatoriosService  serviço de relatórios
     */
    public MenuRelatorios(Scanner scanner, RelatoriosService relatoriosService) {
        this.scanner            = scanner;
        this.relatoriosService  = relatoriosService;
    }
 
    /**
     * Abre o menu de relatórios.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            System.out.println("\n=== RELATÓRIOS ===");
            System.out.println("1 - Relatório diário");
            System.out.println("2 - Relatório mensal");
            System.out.println("3 - Balanço mensal");
            System.out.println("4 - Listar relatórios gerados");
            System.out.println("5 - Listar balanços gerados");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> gerarRelatorioDiario();
                case 2 -> gerarRelatorioMensal();
                case 3 -> gerarBalanco();
                case 4 -> listarRelatoriosGerados();
                case 5 -> listarBalancosGerados();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe um relatório completo. */
    public void exibirRelatorio(Relatorio rel) {
        System.out.println("\n==========================================");
        System.out.println(" RELATÓRIO: " + rel.getDataInicio() + " a " + rel.getDataFim());
        System.out.println("==========================================");
        System.out.printf(" Total de pedidos  : %d%n", rel.getTotalPedidos());
        System.out.printf(" Total arrecadado  : R$ %.2f%n", rel.getTotalArrecadado());
        System.out.printf(" Ticket médio      : R$ %.2f%n", rel.getTicketMedio());
        System.out.println("\n--- Produtos mais vendidos ---");
        for (Map.Entry<Produto, Integer> e : rel.getProdutosMaisVendidos().entrySet()) {
            System.out.printf("  %s — %d un.%n", e.getKey().getDescricao(), e.getValue());
        }
        System.out.println("==========================================");
    }
 
    /** Exibe um balanço financeiro. */
    public void exibirBalanco(Balanco b) {
        System.out.println("\n==========================================");
        System.out.println(" BALANÇO: " + b.getDataInicio() + " a " + b.getDataFim());
        System.out.println("==========================================");
        System.out.printf(" Receita           : R$ %.2f%n", b.getReceita());
        System.out.printf(" Custo (fornec.)   : R$ %.2f%n", b.getCusto());
        System.out.printf(" Lucro bruto       : R$ %.2f%n", b.getLucro());
        System.out.printf(" Cancelamentos     : %d%n", b.getQtdCancelamentos());
        System.out.printf(" Valor retido (35%%): R$ %.2f%n", b.getTotalRetido());
        System.out.printf(" Valor devolvido   : R$ %.2f%n", b.getTotalDevolvido());
        System.out.println("==========================================");
    }
 
    /** Exibe uma lista resumida de relatórios gerados. */
    public void exibirListaRelatorios(List<Relatorio> relatorios) {
        if (relatorios.isEmpty()) {
            System.out.println("Nenhum relatório gerado.");
            return;
        }
        System.out.println("\n--- Relatórios gerados ---");
        for (Relatorio r : relatorios) System.out.println(r);
    }
 
    /** Exibe uma lista resumida de balanços gerados. */
    public void exibirListaBalancos(List<Balanco> balancos) {
        if (balancos.isEmpty()) {
            System.out.println("Nenhum balanço gerado.");
            return;
        }
        System.out.println("\n--- Balanços gerados ---");
        for (Balanco b : balancos) System.out.println(b);
    }
 
    // Ações do menu
 
 
    private void gerarRelatorioDiario() {
        LocalDate data = lerData("Data (AAAA-MM-DD): ");
        if (data == null) return;
        Relatorio rel = relatoriosService.gerarDiario(data);
        exibirRelatorio(rel);
    }
 
    private void gerarRelatorioMensal() {
        int[] mesAno = lerMesAno();
        Relatorio rel = relatoriosService.gerarMensal(mesAno[0], mesAno[1]);
        exibirRelatorio(rel);
    }
 
    private void gerarBalanco() {
        int[] mesAno = lerMesAno();
        Balanco b = relatoriosService.gerarBalancoMensal(mesAno[0], mesAno[1]);
        exibirBalanco(b);
    }
 
    private void listarRelatoriosGerados() {
        exibirListaRelatorios(relatoriosService.listarRelatorios());
    }
 
    private void listarBalancosGerados() {
        exibirListaBalancos(relatoriosService.listarBalancos());
    }
 
    /**
     * Lê uma data no formato AAAA-MM-DD.
     *
     * @param prompt mensagem exibida antes do campo
     * @return data lida ou {@code null} se formato inválido
     */
    public LocalDate lerData(String prompt) {
        System.out.print(prompt);
        try {
            return LocalDate.parse(scanner.nextLine().trim());
        } catch (DateTimeParseException e) {
            System.out.println("[ERRO] Formato inválido.");
            return null;
        }
    }
 
    /**
     * Lê mês e ano via console.
     *
     * @return array [mes, ano]
     */
    public int[] lerMesAno() {
        int mes = lerInt("Mês (1-12): ");
        int ano = lerInt("Ano (ex: 2025): ");
        return new int[]{mes, ano};
    }
 
    private int lerInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Digite um número válido: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }
}