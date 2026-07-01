package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.ClienteService;
import poo.sistemahamburgueria.services.PedidoService;
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo gerenciamento de clientes.
 *
 * <p>Oferece CRUD completo de clientes e exibe o histórico de pedidos
 * de cada cliente, atendendo ao requisito 8 do enunciado.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuCliente {
 
    private final Scanner scanner;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;
 
    /**
     * @param scanner        scanner compartilhado
     * @param clienteService serviço de clientes
     * @param pedidoService  serviço de pedidos (para histórico do cliente)
     */
    public MenuCliente(Scanner scanner, ClienteService clienteService,
                           PedidoService pedidoService) {
        this.scanner        = scanner;
        this.clienteService = clienteService;
        this.pedidoService  = pedidoService;
    }
 
    /**
     * Abre o menu de clientes.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            System.out.println("\n=== CLIENTES ===");
            System.out.println("1 - Listar clientes");
            System.out.println("2 - Buscar cliente");
            System.out.println("3 - Incluir cliente");
            System.out.println("4 - Editar cliente");
            System.out.println("5 - Remover cliente");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> listarClientes();
                case 2 -> buscarCliente();
                case 3 -> incluirCliente();
                case 4 -> editarCliente();
                case 5 -> removerCliente();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe os dados de um cliente. */
    public void exibirCliente(Cliente cliente) {
        System.out.println("\n--- Cliente ---");
        System.out.println(cliente);
    }
 
    /** Exibe uma lista de clientes. */
    public void exibirListaClientes(List<Cliente> clientes) {
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        System.out.println("\n--- Lista de Clientes ---");
        for (Cliente c : clientes) System.out.println(c);
    }
 
    /**
     * Exibe o histórico de pedidos de um cliente.
     *
     * @param pedidos pedidos do cliente
     */
    public void exibirHistoricoPedidos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            System.out.println("Este cliente não possui pedidos.");
            return;
        }
        System.out.println("\n--- Histórico de Pedidos ---");
        for (Pedido p : pedidos) System.out.println(p);
    }
 
    // ===================================================================
    // Ações do menu
    // ===================================================================
 
    private void listarClientes() {
        System.out.println("1 - Ordenar por nome  2 - Ordenar por ID");
        int op = lerInt("Opção: ");
        List<Cliente> lista = op == 1
                ? clienteService.ordenarPorNome()
                : clienteService.ordenarPorId();
        exibirListaClientes(lista);
    }
 
    private void buscarCliente() {
        int id = lerInt("ID do cliente: ");
        Cliente c = clienteService.buscar(id);
        if (c == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        exibirCliente(c);
        System.out.println("Ver histórico de pedidos? (1-Sim / 0-Não)");
        if (lerInt("") == 1) {
            exibirHistoricoPedidos(pedidoService.buscarPorCliente(id));
        }
    }
 
    private void incluirCliente() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();
        Endereco end = lerEndereco();
 
        Cliente novo = clienteService.incluir(nome, telefone, end);
        System.out.println("Cliente incluído: " + novo);
    }
 
    private void editarCliente() {
        int id = lerInt("ID do cliente: ");
        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();
        System.out.print("Novo telefone: ");
        String telefone = scanner.nextLine();
        Endereco end = lerEndereco();
 
        boolean ok = clienteService.editar(id, nome, telefone, end);
        System.out.println(ok ? "Cliente editado." : "Cliente não encontrado.");
    }
 
    private void removerCliente() {
        int id = lerInt("ID do cliente: ");
        boolean ok = clienteService.remover(id);
        System.out.println(ok ? "Cliente removido." : "Cliente não encontrado.");
    }
 
    /**
     * Lê os dados de um endereço via console.
     *
     * @return o endereço informado
     */
    private Endereco lerEndereco() {
        System.out.print("Rua: ");
        String rua = scanner.nextLine();
        System.out.print("Número: ");
        String numero = scanner.nextLine();
        System.out.print("Bairro: ");
        String bairro = scanner.nextLine();
        System.out.print("Complemento: ");
        String complemento = scanner.nextLine();
        return new Endereco(rua, numero, bairro, complemento);
    }
 
    private int lerInt(String prompt) {
        if (!prompt.isEmpty()) System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Digite um número válido: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }
}
