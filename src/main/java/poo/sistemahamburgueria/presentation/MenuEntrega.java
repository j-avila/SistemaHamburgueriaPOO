package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.exceptions.MotoqueirosInsuficientesException;
import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.EntregaService;
import poo.sistemahamburgueria.services.PedidoService;
 
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo gerenciamento de entregas e motoqueiros.
 *
 * <p>Permite cadastrar motoqueiros, listar disponíveis, buscar por bairro
 * e confirmar entregas concluídas — atendendo ao requisito do enunciado
 * de que "o colaborador acessa o sistema e informa a venda concluída".
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuEntrega {
 
    private final Scanner scanner;
    private final EntregaService entregaService;
    private final PedidoService pedidoService;
 
    /**
     * @param scanner        scanner compartilhado
     * @param entregaService serviço de entregas e motoqueiros
     * @param pedidoService  serviço de pedidos (para listar pedidos prontos)
     */
    public MenuEntrega(Scanner scanner, EntregaService entregaService,
                           PedidoService pedidoService) {
        this.scanner        = scanner;
        this.entregaService = entregaService;
        this.pedidoService  = pedidoService;
    }
 
    /**
     * Abre o menu de entregas.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            System.out.println("\n=== ENTREGAS ===");
            System.out.println("1 - Listar motoqueiros");
            System.out.println("2 - Listar disponíveis");
            System.out.println("3 - Buscar por bairro");
            System.out.println("4 - Incluir motoqueiro");
            System.out.println("5 - Remover motoqueiro");
            System.out.println("6 - Confirmar entrega");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> listarMotoqueiros();
                case 2 -> listarDisponiveis();
                case 3 -> buscarPorBairro();
                case 4 -> incluirMotoqueiro();
                case 5 -> removerMotoqueiro();
                case 6 -> confirmarEntregaPedido();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe dados de um motoqueiro. */
    public void exibirMotoqueiro(Motoqueiro m) {
        System.out.println(m);
    }
 
    /** Exibe lista de motoqueiros. */
    public void exibirListaMotoqueiros(List<Motoqueiro> motoqueiros) {
        if (motoqueiros.isEmpty()) {
            System.out.println("Nenhum motoqueiro encontrado.");
            return;
        }
        System.out.println("\n--- Motoqueiros ---");
        for (Motoqueiro m : motoqueiros) System.out.println(m);
    }
 
    // Ações do menu
 
    private void listarMotoqueiros() {
        exibirListaMotoqueiros(entregaService.listarMotoqueiros());
    }
 
    private void listarDisponiveis() {
        exibirListaMotoqueiros(entregaService.listarDisponiveis());
    }
 
    private void buscarPorBairro() {
        System.out.print("Nome do bairro: ");
        String bairro = scanner.nextLine();
        exibirListaMotoqueiros(entregaService.buscarPorBairro(bairro));
    }
 
    private void incluirMotoqueiro() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Telefone (WhatsApp): ");
        String telefone = scanner.nextLine();
 
        List<String> bairros = new ArrayList<>();
        System.out.println("Digite os bairros atendidos (Enter em branco para finalizar):");
        while (true) {
            System.out.print("Bairro: ");
            String b = scanner.nextLine().trim();
            if (b.isEmpty()) break;
            bairros.add(b);
        }
 
        Motoqueiro novo = entregaService.incluirMotoqueiro(nome, telefone, bairros);
        System.out.println("Motoqueiro incluído: " + novo);
    }
 
    private void removerMotoqueiro() {
        int id = lerInt("ID do motoqueiro: ");
        try {
            boolean ok = entregaService.removerMotoqueiro(id);
            System.out.println(ok ? "Motoqueiro removido." : "Motoqueiro não encontrado.");
        } catch (MotoqueirosInsuficientesException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }
 
    /**
     * Lista pedidos prontos para entrega e registra a conclusão.
     */
    public void confirmarEntregaPedido() {
        // Lista pedidos com status PRONTO
        List<Pedido> prontos = new ArrayList<>();
        for (Pedido p : pedidoService.listarTodos()) {
            if (p.getStatus() == StatusPedido.PRONTO) prontos.add(p);
        }
 
        if (prontos.isEmpty()) {
            System.out.println("Nenhum pedido pronto para entrega.");
            return;
        }
 
        System.out.println("\n--- Pedidos prontos para entrega ---");
        for (Pedido p : prontos) System.out.println(p);
 
        int pedidoId = lerInt("ID do pedido entregue: ");
        int motoId   = lerInt("ID do motoqueiro: ");
 
        entregaService.confirmarEntrega(pedidoId, motoId);
        System.out.println("Entrega confirmada. Pedido marcado como ENTREGUE.");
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