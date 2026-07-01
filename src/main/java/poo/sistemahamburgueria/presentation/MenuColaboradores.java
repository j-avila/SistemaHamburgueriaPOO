package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.Administrador;
import poo.sistemahamburgueria.entidades.Colaborador;
import poo.sistemahamburgueria.entidades.Usuario;
import poo.sistemahamburgueria.services.ColaboradoresService;
import java.util.List;
import java.util.Scanner;
 
/**
 * View responsável pelo gerenciamento de colaboradores e administradores.
 *
 * <p>Exibe menu com CRUD completo para administradores.
 * Para colaboradores comuns, exibe apenas a opção de alterar própria senha.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuColaboradores {
 
    private final Scanner scanner;
    private final ColaboradoresService colaboradoresService;
 
    /**
     * @param scanner               scanner compartilhado
     * @param colaboradoresService  serviço de colaboradores
     */
    public MenuColaboradores(Scanner scanner, ColaboradoresService colaboradoresService) {
        this.scanner               = scanner;
        this.colaboradoresService  = colaboradoresService;
    }
 
    /**
     * Abre o menu de colaboradores.
     * Admin vê CRUD completo; colaborador vê apenas alteração de senha.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void abrir(Usuario usuarioLogado) {
        int opcao;
        do {
            if (usuarioLogado instanceof Administrador) {
                System.out.println("\n=== GERENCIAR COLABORADORES ===");
                System.out.println("1 - Listar colaboradores");
                System.out.println("2 - Buscar colaborador");
                System.out.println("3 - Incluir colaborador");
                System.out.println("4 - Incluir administrador");
                System.out.println("5 - Editar colaborador");
                System.out.println("6 - Remover colaborador");
                System.out.println("7 - Alterar minha senha");
                System.out.println("0 - Voltar");
            } else {
                System.out.println("\n=== MINHA CONTA ===");
                System.out.println("1 - Alterar minha senha");
                System.out.println("0 - Voltar");
            }
 
            opcao = lerInt("Opção: ");
 
            if (usuarioLogado instanceof Administrador) {
                switch (opcao) {
                    case 1 -> listarColaboradores();
                    case 2 -> buscarColaborador();
                    case 3 -> incluirColaborador();
                    case 4 -> incluirAdministrador();
                    case 5 -> editarColaborador();
                    case 6 -> removerColaborador();
                    case 7 -> alterarMinhaSenha(usuarioLogado);
                    case 0 -> System.out.println("Voltando...");
                    default -> System.out.println("[AVISO] Opção inválida.");
                }
            } else {
                switch (opcao) {
                    case 1 -> alterarMinhaSenha(usuarioLogado);
                    case 0 -> System.out.println("Voltando...");
                    default -> System.out.println("[AVISO] Opção inválida.");
                }
            }
        } while (opcao != 0);
    }
 
    /** Exibe dados de um usuário. */
    public void exibirUsuario(Usuario u) {
        System.out.println("\n--- Usuário ---");
        System.out.println(u);
    }
 
    /** Exibe lista de usuários. */
    public void exibirListaUsuarios(List<Usuario> usuarios) {
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        System.out.println("\n--- Lista de Usuários ---");
        for (Usuario u : usuarios) System.out.println(u);
    }
 
    // ===================================================================
    // Ações do menu
    // ===================================================================
 
    private void listarColaboradores() {
        exibirListaUsuarios(colaboradoresService.listarTodos());
    }
 
    private void buscarColaborador() {
        int id = lerInt("ID do colaborador: ");
        Usuario u = colaboradoresService.buscar(id);
        if (u == null) System.out.println("Colaborador não encontrado.");
        else exibirUsuario(u);
    }
 
    private void incluirColaborador() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Login: ");
        String login = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        System.out.print("Cargo: ");
        String cargo = scanner.nextLine();
 
        Colaborador novo = colaboradoresService.incluirColaborador(login, senha, nome, cpf, cargo);
        System.out.println("Colaborador incluído: " + novo);
    }
 
    private void incluirAdministrador() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Login: ");
        String login = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
 
        Administrador novo = colaboradoresService.incluirAdministrador(login, senha, nome, cpf);
        System.out.println("Administrador incluído: " + novo);
    }
 
    private void editarColaborador() {
        int id = lerInt("ID do colaborador: ");
        System.out.print("Novo nome: ");
        String nome = scanner.nextLine();
        System.out.print("Novo CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Novo cargo: ");
        String cargo = scanner.nextLine();
 
        boolean ok = colaboradoresService.editar(id, nome, cpf, cargo);
        System.out.println(ok ? "Colaborador editado." : "Colaborador não encontrado.");
    }
 
    private void removerColaborador() {
        int id = lerInt("ID do colaborador: ");
        boolean ok = colaboradoresService.remover(id);
        System.out.println(ok ? "Colaborador removido." : "Colaborador não encontrado.");
    }
 
    /**
     * Permite que o usuário logado altere sua própria senha.
     *
     * @param usuarioLogado usuário da sessão atual
     */
    public void alterarMinhaSenha(Usuario usuarioLogado) {
        System.out.print("Senha atual: ");
        String senhaAtual = scanner.nextLine();
        System.out.print("Nova senha: ");
        String novaSenha = scanner.nextLine();
 
        boolean ok = colaboradoresService.alterarSenha(
                usuarioLogado.getId(), senhaAtual, novaSenha);
        System.out.println(ok ? "Senha alterada com sucesso." : "Senha atual incorreta.");
    }
 
    // funçao auxiliar de leitura
 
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