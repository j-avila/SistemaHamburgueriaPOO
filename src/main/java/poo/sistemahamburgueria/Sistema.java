package poo.sistemahamburgueria;

import poo.sistemahamburgueria.services.*;
import poo.sistemahamburgueria.presentation.*;
 
import java.util.Scanner;
import poo.sistemahamburgueria.entidades.Usuario;
 
/**
 * Ponto de entrada e orquestrador central do sistema da hamburgueria.
 *
 * <p>Implementa o padrão <b>Singleton</b> — apenas uma instância existe
 * durante toda a execução. Responsável por:
 * <ol>
 *   <li>Instanciar todos os services na ordem correta de dependências.</li>
 *   <li>Carregar os dados persistidos em JSON.</li>
 *   <li>Montar as views injetando os services necessários.</li>
 *   <li>Executar o loop principal: login → menu → logout → repete.</li>
 * </ol>
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class Sistema {
 
    /** Instância única do sistema*/
    private static Sistema instancia;
 
    /** Scanner compartilhado por todas as views — criado uma única vez. */
    private final Scanner scanner;

    // Services
    private ColaboradoresService colaboradoresService;
    private AutenticacaoService autenticacaoService;
    private ClienteService clienteService;
    private EstoqueService estoqueService;
    private ProdutosService produtosService;
    private PedidoService pedidoService;
    private EntregaService entregaService;
    private RelatoriosService relatoriosService;
 
    // Views
    private MenuAutenticacao menuAutenticacao;
    private MenuPrincipal menuPrincipal;
 
    /**
     * Construtor privado — impede instanciação externa.
     */
    private Sistema() {
        this.scanner = new Scanner(System.in);
    }
 
    /**
     * Retorna a única instância do sistema, criando-a na primeira chamada.
     *
     * @return instância única de {@link Sistema}
     */
    public static Sistema getInstance() {
        if (instancia == null) {
            instancia = new Sistema();
        }
        return instancia;
    }
 
    /**
     * Inicializa o sistema em duas etapas:
     * <ol>
     *   <li>Cria e carrega todos os services na ordem de dependências.</li>
     *   <li>Monta todas as views injetando os services correspondentes.</li>
     * </ol>
     *
     * <p>Deve ser chamado uma única vez antes de {@link #executar()}.
     */
    public void inicializar() {
        System.out.println("Inicializando sistema...");
 
        // --- Grupo 1: sem dependências externas ---
        colaboradoresService = new ColaboradoresService();
        clienteService       = new ClienteService();
        estoqueService       = new EstoqueService();
 
        // --- Grupo 2: dependem do grupo 1 ---
        autenticacaoService = new AutenticacaoService(colaboradoresService);
        produtosService     = new ProdutosService(estoqueService);
 
        // --- Grupo 3: dependem do grupo 2 ---
        pedidoService = new PedidoService(estoqueService, clienteService);
 
        // --- Grupo 4: dependem do grupo 3 ---
        entregaService    = new EntregaService(pedidoService);
        relatoriosService = new RelatoriosService(pedidoService, estoqueService);
 
        // --- Carregar dados persistidos ---
        colaboradoresService.carregar();
        clienteService.carregar();
        estoqueService.carregar();
        produtosService.carregar();
        pedidoService.carregar();
        entregaService.carregar();
        relatoriosService.carregar();
 
        // --- Montar views com seus services ---
        MenuProdutos menuProdutos = new MenuProdutos(
                scanner, produtosService, estoqueService);
 
        MenuEstoque menuEstoque = new MenuEstoque(
                scanner, estoqueService);
 
        MenuCliente menuCliente = new MenuCliente(
                scanner, clienteService, pedidoService);
 
        MenuPedido menuPedido = new MenuPedido(
                scanner, pedidoService, clienteService, produtosService);
 
        MenuEntrega menuEntrega = new MenuEntrega(
                scanner, entregaService, pedidoService);
 
        MenuRelatorios menuRelatorios = new MenuRelatorios(
                scanner, relatoriosService);
 
        MenuColaboradores menuColaboradores = new MenuColaboradores(
                scanner, colaboradoresService);
 
        menuPrincipal = new MenuPrincipal(
                scanner,
                menuProdutos,
                menuEstoque,
                menuCliente,
                menuPedido,
                menuEntrega,
                menuRelatorios,
                menuColaboradores);
 
        menuAutenticacao = new MenuAutenticacao(scanner, autenticacaoService);
 
        System.out.println("Sistema pronto.\n");
    }
 
    /**
     * Loop principal da aplicação.
     *
     * <p>Executa indefinidamente: exibe login → roda menu principal →
     * faz logout → volta para login. O sistema só encerra via
     * interrupção externa (CTRL+C) ou fechamento do terminal.
     */
    public void executar() {
        while (true) {
            Usuario logado = menuAutenticacao.realizarLogin();
            menuPrincipal.exibir(logado);
            autenticacaoService.logout();
            System.out.println("\nSessão encerrada.\n");
        }
    }
 

    // main
    /**
     * Método principal — instancia o {@link Sistema}, inicializa e executa.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        Sistema sistema = Sistema.getInstance();
        sistema.inicializar();
        sistema.executar();
    }
}
