package poo.sistemahamburgueria.presentation;

import poo.sistemahamburgueria.entidades.Usuario;
import poo.sistemahamburgueria.services.AutenticacaoService;
import java.util.Scanner;
 
/**
 * View responsável pela tela de login do sistema.
 *
 * <p>Exibe a interface de autenticação, lê as credenciais do usuário
 * e delega a validação para {@link AutenticacaoService}.
 * Fica em loop até que um login válido seja fornecido.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class MenuAutenticacao{
 
    private final Scanner scanner;
    private final AutenticacaoService autenticacaoService;
 
    /**
     * @param scanner             scanner compartilhado do sistema
     * @param autenticacaoService serviço de autenticação
     */
    public MenuAutenticacao(Scanner scanner, AutenticacaoService autenticacaoService) {
        this.scanner             = scanner;
        this.autenticacaoService = autenticacaoService;
    }
 
    /**
     * Exibe a tela de login em loop até que credenciais válidas sejam fornecidas.
     *
     * @return o {@link Usuario} autenticado (nunca {@code null})
     */
    public Usuario realizarLogin() {
        Usuario logado = null;
        while (logado == null) {
            exibirTelaLogin();
            String login = lerLogin();
            String senha = lerSenha();
            logado = autenticacaoService.autenticar(login, senha);
            if (logado == null) exibirErroLogin();
        }
        return logado;
    }
 
    /** Exibe o cabeçalho da tela de login. */
    public void exibirTelaLogin() {
        System.out.println("\n==========================================");
        System.out.println("         HAMBURGUERIA — LOGIN             ");
        System.out.println("==========================================");
        System.out.print("Login: ");
    }
 
    /**
     * Lê o login digitado.
     * @return login informado
     */
    public String lerLogin() {
        return scanner.nextLine().trim();
    }
 
    /**
     * Solicita e lê a senha.
     * @return senha informada
     */
    public String lerSenha() {
        System.out.print("Senha: ");
        return scanner.nextLine().trim();
    }
 
    /** Exibe mensagem de erro para credenciais inválidas. */
    public void exibirErroLogin() {
        System.out.println("\n[ERRO] Login ou senha incorretos. Tente novamente.");
    }
}
