package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.exceptions.EstoqueInsuficienteException;
import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.ClienteService;
import poo.sistemahamburgueria.services.PedidoService;
import poo.sistemahamburgueria.services.ProdutosService;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo gerenciamento de pedidos.
 *
 * <p>Oferece inclusão, cancelamento, remoção, busca por período
 * e listagem de pedidos. Depende de {@link ClienteService} e
 * {@link ProdutosService} para compor os dados de um novo pedido.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuPedido{
 
    private final Scanner scanner;
    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final ProdutosService produtosService;
 
    /**
     * @param scanner         scanner compartilhado
     * @param pedidoService   serviço de pedidos
     * @param clienteService  serviço de clientes (para buscar o cliente do pedido)
     * @param produtosService serviço de produtos (para montar os itens do pedido)
     */
    public MenuPedido(Scanner scanner, PedidoService pedidoService,
                          ClienteService clienteService, ProdutosService produtosService) {
        this.scanner         = scanner;
        this.pedidoService   = pedidoService;
        this.clienteService  = clienteService;
        this.produtosService = produtosService;
    }
 
    /**
     * Abre o menu de pedidos.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            System.out.println("\n=== PEDIDOS ===");
            System.out.println("1 - Listar pedidos");
            System.out.println("2 - Buscar pedido");
            System.out.println("3 - Novo pedido");
            System.out.println("4 - Cancelar pedido");
            System.out.println("5 - Remover pedido");
            System.out.println("6 - Buscar por período");
            System.out.println("0 - Voltar");
 
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> listarPedidos();
                case 2 -> buscarPedido();
                case 3 -> incluirPedido();
                case 4 -> cancelarPedido();
                case 5 -> removerPedido();
                case 6 -> buscarPorPeriodo();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("[AVISO] Opção inválida.");
            }
        } while (opcao != 0);
    }
 
    /** Exibe os dados de um pedido. */
    public void exibirPedido(Pedido p) {
        System.out.println("\n--- Pedido ---");
        System.out.println(p);
        System.out.println("Itens:");
        for (ItemPedido item : p.getItens()) System.out.println("  " + item);
        System.out.printf("Total: R$ %.2f%n", p.calcularTotal());
    }
 
    /** Exibe lista de pedidos. */
    public void exibirListaPedidos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido encontrado.");
            return;
        }
        System.out.println("\n--- Pedidos ---");
        for (Pedido p : pedidos) System.out.println(p);
    }
 
    /** Exibe os dados de um extrato. */
    public void exibirExtrato(Extrato e) {
        System.out.println("\n--- Extrato ---");
        System.out.println(e);
    }
 
    // Ações do menu
 
    private void listarPedidos() {
        System.out.println("1 - Por data  2 - Por valor");
        int op = lerInt("Ordenar por: ");
        List<Pedido> lista = op == 1
                ? pedidoService.ordenarPorData()
                : pedidoService.ordenarPorValor();
        exibirListaPedidos(lista);
    }
 
    private void buscarPedido() {
        int id = lerInt("ID do pedido: ");
        Pedido p = pedidoService.buscar(id);
        if (p == null) System.out.println("Pedido não encontrado.");
        else exibirPedido(p);
    }
 
    private void incluirPedido() {
        // 1. Selecionar cliente
        int clienteId = lerInt("ID do cliente: ");
        Cliente cliente = clienteService.buscar(clienteId);
        if (cliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
 
        // 2. Montar itens
        List<ItemPedido> itens = new ArrayList<>();
        boolean adicionando = true;
        while (adicionando) {
            int prodId = lerInt("ID do produto (0 para finalizar): ");
            if (prodId == 0) break;
            Produto prod = produtosService.buscar(prodId);
            if (prod == null) {
                System.out.println("Produto não encontrado.");
                continue;
            }
            int qtd = lerInt("Quantidade: ");
            itens.add(new ItemPedido(prod, qtd));
            System.out.println("Item adicionado.");
        }
        if (itens.isEmpty()) {
            System.out.println("Nenhum item adicionado. Pedido cancelado.");
            return;
        }
 
        // 3. Endereço de entrega
        System.out.println("Usar endereço cadastrado do cliente? (1-Sim / 0-Não)");
        Endereco endEntrega;
        if (lerInt("") == 1) {
            endEntrega = cliente.getEndereco();
        } else {
            endEntrega = lerEndereco();
        }
 
        // 4. Forma de pagamento
        System.out.println("Forma de pagamento:");
        System.out.println("1-Dinheiro  2-Cartão Crédito  3-Cartão Débito  4-PIX");
        int fpOp = lerInt("Opção: ");
        FormaPagamento fp = switch (fpOp) {
            case 2 -> FormaPagamento.CARTAO_CREDITO;
            case 3 -> FormaPagamento.CARTAO_DEBITO;
            case 4 -> FormaPagamento.PIX;
            default -> FormaPagamento.DINHEIRO;
        };
 
        // 5. Realizar pedido
        try {
            Pedido novo = pedidoService.realizarPedido(cliente, itens, endEntrega, fp);
            exibirPedido(novo);
            System.out.printf("Total: R$ %.2f%n", novo.calcularTotal());
        } catch (EstoqueInsuficienteException e) {
            System.out.println("[ERRO] " + e.getMessage());
        }
    }
 
    private void cancelarPedido() {
        int id = lerInt("ID do pedido: ");
        Extrato extrato = pedidoService.cancelarPedido(id);
        if (extrato == null) System.out.println("Pedido não encontrado ou já cancelado.");
        else exibirExtrato(extrato);
    }
 
    private void removerPedido() {
        int id = lerInt("ID do pedido: ");
        boolean ok = pedidoService.removerPedido(id);
        System.out.println(ok ? "Pedido removido." : "Pedido não encontrado.");
    }
 
    private void buscarPorPeriodo() {
        LocalDate[] periodo = lerPeriodoBusca();
        if (periodo == null) return;
        List<Pedido> pedidos = pedidoService.buscarPorPeriodo(periodo[0], periodo[1]);
        exibirListaPedidos(pedidos);
    }
 
    /**
     * Lê um intervalo de datas para busca de pedidos.
     *
     * @return array com [dataInicio, dataFim] ou {@code null} se formato inválido
     */
    public LocalDate[] lerPeriodoBusca() {
        try {
            System.out.print("Data inicial (AAAA-MM-DD): ");
            LocalDate inicio = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("Data final   (AAAA-MM-DD): ");
            LocalDate fim = LocalDate.parse(scanner.nextLine().trim());
            return new LocalDate[]{inicio, fim};
        } catch (DateTimeParseException e) {
            System.out.println("[ERRO] Formato de data inválido.");
            return null;
        }
    }
 
    private Endereco lerEndereco() {
        System.out.print("Rua: ");         String rua = scanner.nextLine();
        System.out.print("Número: ");      String numero = scanner.nextLine();
        System.out.print("Bairro: ");      String bairro = scanner.nextLine();
        System.out.print("Complemento: "); String comp = scanner.nextLine();
        return new Endereco(rua, numero, bairro, comp);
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