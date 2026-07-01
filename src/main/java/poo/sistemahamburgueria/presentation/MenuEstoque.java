package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.EstoqueService;
import poo.sistemahamburgueria.exceptions.IngredienteNaoEncontradoException;
 
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo controle de estoque de ingredientes.
 *
 * <p>Exibe o estoque, emite alertas de reposição e registra
 * recebimentos de fornecedores.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuEstoque{
 
    private final Scanner scanner;
    private final EstoqueService estoqueService;
 
    /**
     * @param scanner        scanner compartilhado
     * @param estoqueService serviço de estoque
     */
    public MenuEstoque(Scanner scanner, EstoqueService estoqueService) {
        this.scanner        = scanner;
        this.estoqueService = estoqueService;
    }
 
    /**
     * Abre o menu de estoque.
     * Exibe alertas proativamente ao abrir.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        // Alertas proativos ao abrir o menu
        List<Ingrediente> alertas = estoqueService.emitirAlertas();
        if (!alertas.isEmpty()) exibirAlertas(alertas);
 
        int opcao;
        do {
            System.out.println("\n=== ESTOQUE ===");
            System.out.println("1 - Verificar estoque");
            System.out.println("2 - Buscar ingrediente");
            System.out.println("3 - Receber de fornecedor");
            System.out.println("4 - Ver alertas de reposição");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> verificarEstoque();
                case 2 -> buscarIngrediente();
                case 3 -> receberFornecedor();
                case 4 -> exibirAlertas(estoqueService.emitirAlertas());
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe os dados de um ingrediente. */
    public void exibirIngrediente(Ingrediente ing) {
        System.out.println(ing);
    }
 
    /** Exibe a lista completa de ingredientes. */
    public void exibirListaIngredientes(List<Ingrediente> ingredientes) {
        if (ingredientes.isEmpty()) {
            System.out.println("Estoque vazio.");
            return;
        }
        System.out.println("\n--- Estoque ---");
        for (Ingrediente ing : ingredientes) System.out.println(ing);
    }
 
    /**
     * Exibe ingredientes em alerta de reposição.
     *
     * @param alertas ingredientes abaixo do nível mínimo
     */
    public void exibirAlertas(List<Ingrediente> alertas) {
        if (alertas.isEmpty()) {
            System.out.println("Nenhum ingrediente em alerta.");
            return;
        }
        System.out.println("\n[!] ALERTAS DE REPOSIÇÃO:");
        for (Ingrediente ing : alertas) {
            System.out.printf("  >> %s: %.2f %s (mín: %.2f)%n",
                    ing.getNome(), ing.getQtdAtual(),
                    ing.getUnidadeMedida(), ing.getQtdMinima());
        }
    }
 
    // Ações do menu
 
    private void verificarEstoque() {
        exibirListaIngredientes(estoqueService.verificarEstoque());
    }
 
    private void buscarIngrediente() {
        int id = lerInt("ID do ingrediente: ");
        Ingrediente ing = estoqueService.buscarIngrediente(id);
        if (ing == null) System.out.println("Ingrediente não encontrado.");
        else exibirIngrediente(ing);
    }
 
    private void receberFornecedor() {
        exibirListaIngredientes(estoqueService.verificarEstoque());
        int id = lerInt("ID do ingrediente recebido: ");
        double qtd = lerDouble("Quantidade recebida: ");
        double custo = lerDouble("Custo total (R$): ");
 
        try {
            boolean ok = estoqueService.receberFornecedor(id, qtd, custo);
            System.out.println(ok ? "Recebimento registrado." : "Ingrediente não encontrado.");
        } catch (IngredienteNaoEncontradoException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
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
 
    private double lerDouble(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            System.out.print("Digite um valor válido: ");
            scanner.next();
        }
        double val = scanner.nextDouble();
        scanner.nextLine();
        return val;
    }
}