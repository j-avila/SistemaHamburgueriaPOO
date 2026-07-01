package poo.sistemahamburgueria.services;

import poo.sistemahamburgueria.entidades.Administrador;
import poo.sistemahamburgueria.entidades.Usuario;
 
/**
 * Serviço responsável pela autenticação de usuários no sistema.
 *
 * <p>Depende de {@link ColaboradoresService} para buscar usuários pelo login,
 * seguindo o princípio de responsabilidade única: não mantém lista própria
 * de usuários, apenas delega a busca e valida as credenciais.
 *
 * <p>Mantém o {@link Usuario} logado em {@link #usuarioLogado} enquanto
 * a sessão estiver ativa.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class AutenticacaoService {
 
    /** Serviço de onde os usuários são buscados para validação. */
    private final ColaboradoresService colaboradoresService;
 
    /** Usuário atualmente logado; {@code null} se não há sessão ativa. */
    private Usuario usuarioLogado;
 
    /**
     * Cria o serviço de autenticação injetando a dependência de colaboradores.
     *
     * @param colaboradoresService serviço que mantém os usuários cadastrados
     */
    public AutenticacaoService(ColaboradoresService colaboradoresService) {
        this.colaboradoresService = colaboradoresService;
        this.usuarioLogado = null;
    }
 
    // AUTENTICAR / LOGOUT

    /**
     * Valida as credenciais fornecidas e, se corretas, inicia a sessão.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Busca o usuário pelo login em {@link ColaboradoresService}.</li>
     *   <li>Compara a senha fornecida com a armazenada.</li>
     *   <li>Se válido, armazena em {@link #usuarioLogado} e retorna o objeto.</li>
     * </ol>
     *
     * @param login login de acesso
     * @param senha senha de acesso
     * @return o {@link Usuario} autenticado, ou {@code null} se inválido
     */
    public Usuario autenticar(String login, String senha) {
        Usuario usuario = colaboradoresService.buscarPorLogin(login);
        if (usuario == null) return null;
        if (!usuario.getSenha().equals(senha)) return null;
 
        this.usuarioLogado = usuario;
        return usuarioLogado;
    }
 
    /**
     * Encerra a sessão atual, limpando o usuário logado.
     * Chamado pelo {@code Sistema} após o usuário escolher "sair".
     */
    public void logout() {
        this.usuarioLogado = null;
    }
 
    // GETTERS
 
    /**
     * Retorna o usuário da sessão ativa.
     *
     * @return usuário logado, ou {@code null} se não há sessão
     */
    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
 
    /**
     * Verifica se o usuário logado é um {@link Administrador}.
     * Utilizado pelas views para exibir ou ocultar opções restritas.
     *
     * @return {@code true} se for Administrador; {@code false} caso contrário
     */
    public boolean isAdmin() {
        return usuarioLogado instanceof Administrador;
    }
}