package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.Administrador;
import poo.sistemahamburgueria.entidades.Usuario;
import java.util.Scanner;
 
/**
 * View principal do sistema, responsável por exibir o menu central
 * e direcionar o usuário para os submenus de cada funcionalidade.
 *
 * <p>Possui todos os submenus como atributos (composição), recebidos
 * no construtor via injeção. O {@code Sistema} é quem os instancia
 * e os injeta aqui.
 *
 * <p>Diferencia automaticamente as opções exibidas conforme o tipo
 * do usuário logado ({@link Administrador} ou {@link poo.sistemahamburgueria.entidades.Colaborador}).
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuPrincipal{
 
    private final Scanner scanner;
    private final MenuProdutos menuProdutos;
    private final MenuEstoque menuEstoque;
    private final MenuCliente menuCliente;
    private final MenuPedido menuPedido;
    private final MenuEntrega menuEntrega;
    private final MenuRelatorios menuRelatorios;
    private final MenuColaboradores menuColaboradores;
 
    /**
     * Injeta todos os submenus no construtor.
     *
     * @param scanner           scanner compartilhado
     * @param menuProdutos      submenu de produtos
     * @param menuEstoque       submenu de estoque
     * @param menuCliente       submenu de clientes
     * @param menuPedido        submenu de pedidos
     * @param menuEntrega       submenu de entregas
     * @param menuRelatorios    submenu de relatórios
     * @param menuColaboradores submenu de colaboradores
     */
    public MenuPrincipal(Scanner scanner,
                             MenuProdutos menuProdutos,
                             MenuEstoque menuEstoque,
                             MenuCliente menuCliente,
                             MenuPedido menuPedido,
                             MenuEntrega menuEntrega,
                             MenuRelatorios menuRelatorios,
                             MenuColaboradores menuColaboradores) {
        this.scanner            = scanner;
        this.menuProdutos       = menuProdutos;
        this.menuEstoque        = menuEstoque;
        this.menuCliente        = menuCliente;
        this.menuPedido         = menuPedido;
        this.menuEntrega        = menuEntrega;
        this.menuRelatorios     = menuRelatorios;
        this.menuColaboradores  = menuColaboradores;
    }
 
    /**
     * Exibe o menu principal em loop até o usuário escolher sair.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void exibir(Usuario usuarioLogado) {
        int opcao;
        do {
            opcao = exibirOpcoes(usuarioLogado);
            if (usuarioLogado instanceof Administrador) {
                switch (opcao) {
                    case 1 -> menuCliente.abrir(usuarioLogado);
                    case 2 -> menuPedido.abrir(usuarioLogado);
                    case 3 -> menuProdutos.abrir(usuarioLogado);
                    case 4 -> menuEstoque.abrir(usuarioLogado);
                    case 5 -> menuEntrega.abrir(usuarioLogado);
                    case 6 -> menuRelatorios.abrir(usuarioLogado);
                    case 7 -> menuColaboradores.abrir(usuarioLogado);
                    case 0 -> System.out.println("Saindo da sessão...");
                    default -> System.out.println("[AVISO] Opção inválida.");
                }
            } else {
                switch (opcao) {
                    case 1 -> menuCliente.abrir(usuarioLogado);
                    case 2 -> menuPedido.abrir(usuarioLogado);
                    case 3 -> menuEntrega.abrir(usuarioLogado);
                    case 4 -> menuColaboradores.abrir(usuarioLogado);
                    case 0 -> System.out.println("Saindo da sessão...");
                    default -> System.out.println("[AVISO] Opção inválida.");
                }
            }
        } while (opcao != 0);
    }
 
    /**
     * Exibe as opções do menu conforme o perfil do usuário e lê a escolha.
     *
     * @param usuarioLogado usuário da sessão atual
     * @return opção escolhida
     */
    public int exibirOpcoes(Usuario usuarioLogado) {
        System.out.println("\n==========================================");
        System.out.printf("  Olá, %s! [%s]%n",
                usuarioLogado.getNome(),
                usuarioLogado instanceof Administrador ? "ADMIN" : "COLABORADOR");
        System.out.println("==========================================");
 
        if (usuarioLogado instanceof Administrador) {
            System.out.println("1 - Clientes");
            System.out.println("2 - Pedidos");
            System.out.println("3 - Produtos / Cardápio");
            System.out.println("4 - Estoque");
            System.out.println("5 - Entregas");
            System.out.println("6 - Relatórios");
            System.out.println("7 - Colaboradores");
        } else {
            System.out.println("1 - Clientes");
            System.out.println("2 - Pedidos");
            System.out.println("3 - Entregas");
            System.out.println("4 - Minha conta");
        }
        System.out.println("0 - Sair");
 
        System.out.print("Opção: ");
        while (!scanner.hasNextInt()) {
            System.out.print("Digite um número válido: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }
}
