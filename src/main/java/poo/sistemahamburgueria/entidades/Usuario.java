package poo.sistemahamburgueria.entidades;

/**
 * Classe abstrata base para todos os usuários do sistema.
 *
 * <p>Concentra os atributos comuns a {@link Administrador} e {@link Colaborador}:
 * credenciais de acesso ({@code login}, {@code senha}) e dados pessoais
 * ({@code nome}, {@code cpf}).
 *
 * <p>A distinção entre tipos é feita via {@code instanceof} pelo
 * {@code AutenticacaoService}, que redireciona para o menu adequado.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */

public abstract class Usuario {
    //atributos
    private int id;
    private String login;
    private String senha;
    private String nome;
    private String cpf;

    /**
     * Construtor completo para a inicialização dos dados básicos de um usuário.
     *
     * @param id    O identificador numérico único do usuário no sistema.
     * @param login O nome de usuário utilizado para acessar o sistema.
     * @param senha A senha de autenticação do usuário.
     * @param nome  O nome completo do usuário.
     * @param cpf   O Cadastro de Pessoas Físicas do usuário.
     */
    public Usuario(int id, String login, String senha, String nome, String cpf) {
        this.id = id;
        this.login = login;
        this.senha = senha;
        this.nome = nome;
        this.cpf = cpf;
    }
    
    //getters e setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    @Override
    public String toString() {
        return "Usuario{" + "id=" + id + ", login=" + login + ", nome=" + nome + ", cpf=" + cpf + '}'; //senha omitida por segurança
    }
}
