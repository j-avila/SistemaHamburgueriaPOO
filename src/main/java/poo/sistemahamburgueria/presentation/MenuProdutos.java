package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.EstoqueService;
import poo.sistemahamburgueria.services.ProdutosService;
import poo.sistemahamburgueria.exceptions.IngredienteNaoEncontradoException;
 
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo gerenciamento do cardápio de produtos.
 *
 * <p>Exibe o cardápio e oferece CRUD de produtos. Depende de
 * {@link EstoqueService} para listar os ingredientes disponíveis
 * no momento do cadastro de um novo produto.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuProdutos{
 
    private final Scanner scanner;
    private final ProdutosService produtosService;
    private final EstoqueService estoqueService;
 
    /**
     * @param scanner         scanner compartilhado
     * @param produtosService serviço de produtos
     * @param estoqueService  serviço de estoque (para listar ingredientes)
     */
    public MenuProdutos(Scanner scanner, ProdutosService produtosService,
                            EstoqueService estoqueService) {
        this.scanner         = scanner;
        this.produtosService = produtosService;
        this.estoqueService  = estoqueService;
    }
 
    /**
     * Abre o menu de produtos.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            System.out.println("\n=== PRODUTOS / CARDÁPIO ===");
            System.out.println("1 - Listar cardápio");
            System.out.println("2 - Buscar produto");
            System.out.println("3 - Incluir produto");
            System.out.println("4 - Editar produto");
            System.out.println("5 - Remover produto");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> listarCardapio();
                case 2 -> buscarProduto();
                case 3 -> incluirProduto();
                case 4 -> editarProduto();
                case 5 -> removerProduto();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe os dados de um produto. */
    public void exibirProduto(Produto p) {
        System.out.println("\n--- Produto ---");
        System.out.println(p);
        System.out.println("Ingredientes: " + p.getIngredientes());
    }
 
    /** Exibe uma lista de produtos. */
    public void exibirListaProdutos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        System.out.println("\n--- Cardápio ---");
        for (Produto p : produtos) System.out.println(p);
    }
 
    // Ações do menu
 
    private void listarCardapio() {
        exibirListaProdutos(produtosService.listarCardapio());
    }
 
    private void buscarProduto() {
        int id = lerInt("ID do produto: ");
        Produto p = produtosService.buscar(id);
        if (p == null) System.out.println("Produto não encontrado.");
        else exibirProduto(p);
    }
 
    private void incluirProduto() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();
        double valor = lerDouble("Valor (R$): ");
 
        System.out.println("\n--- Ingredientes disponíveis ---");
        List<Ingrediente> estoque = estoqueService.verificarEstoque();
        for (Ingrediente ing : estoque) System.out.println(ing);
 
        List<Integer> ids = lerListaIds();
        try {
            Produto novo = produtosService.incluir(nome, descricao, valor, ids);
            System.out.println("Produto incluído: " + novo);
        } catch (IngredienteNaoEncontradoException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }
 
    private void editarProduto() {
        int id = lerInt("ID do produto: ");
        System.out.print("Nova descrição: ");
        String descricao = scanner.nextLine();
        double valor = lerDouble("Novo valor (R$): ");
 
        boolean ok = produtosService.editar(id, descricao, valor);
        System.out.println(ok ? "Produto editado." : "Produto não encontrado.");
    }
 
    private void removerProduto() {
        int id = lerInt("ID do produto: ");
        boolean ok = produtosService.remover(id);
        System.out.println(ok ? "Produto removido." : "Produto não encontrado.");
    }
 
    /**
     * Lê uma lista de IDs separados por vírgula.
     *
     * @return lista de ids informados
     */
    private List<Integer> lerListaIds() {
        System.out.print("IDs dos ingredientes (separados por vírgula): ");
        String linha = scanner.nextLine();
        List<Integer> ids = new ArrayList<>();
        for (String parte : linha.split(",")) {
            try { ids.add(Integer.parseInt(parte.trim())); }
            catch (NumberFormatException ignored) {}
        }
        return ids;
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
