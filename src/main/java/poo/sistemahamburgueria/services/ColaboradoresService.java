package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.entidades.Administrador;
import poo.sistemahamburgueria.entidades.Colaborador;
import poo.sistemahamburgueria.entidades.Usuario;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
 
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
 
/**
 * Serviço responsável pelo gerenciamento de {@link Usuario}s do sistema
 * ({@link Administrador} e {@link Colaborador}).
 *
 * <p>Mantém uma lista polimórfica {@code List<Usuario>} que armazena
 * ambos os tipos — a distinção é feita via {@code instanceof} quando
 * necessário.
 *
 * <p>Persiste os dados em {@value #ARQUIVO_USUARIOS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class ColaboradoresService {
 
    /** Caminho do arquivo JSON de persistência. */
    private static final String ARQUIVO_USUARIOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/usuarios.json";
 
    /** Lista polimórfica de usuários (Administrador e Colaborador). */
    private List<Usuario> usuarios;
 
    /** Contador para geração de IDs sequenciais únicos. */
    private int proximoId;
 
    /**
     * Inicializa o serviço com lista vazia e contador a partir de 1.
     * Dados reais são carregados via {@link #carregar()}.
     */
    public ColaboradoresService() {
        this.usuarios = new ArrayList<>();
        this.proximoId = 1;
    }
 
    
    // INCLUIR
 
    /**
     * Cadastra um novo {@link Colaborador} no sistema.
     *
     * @param login  login de acesso (deve ser único)
     * @param senha  senha inicial de acesso
     * @param nome   nome completo
     * @param cpf    CPF do colaborador
     * @param cargo  função na hamburgueria (ex: "atendente", "cozinheiro")
     * @return o colaborador criado
     */
    public Colaborador incluirColaborador(String login, String senha,
                                          String nome, String cpf, String cargo) {
        Colaborador novo = new Colaborador(proximoId, login, senha, nome, cpf, cargo);
        usuarios.add(novo);
        proximoId++;
        salvar();
        return novo;
    }
 
    /**
     * Cadastra um novo {@link Administrador} no sistema.
     *
     * @param login login de acesso
     * @param senha senha inicial de acesso
     * @param nome  nome completo
     * @param cpf   CPF do administrador
     * @return o administrador criado
     */
    public Administrador incluirAdministrador(String login, String senha,
                                              String nome, String cpf) {
        Administrador novo = new Administrador(proximoId, login, senha, nome, cpf);
        usuarios.add(novo);
        proximoId++;
        salvar();
        return novo;
    }

    // REMOVER

    /**
     * Remove um usuário pelo seu {@code id}.
     *
     * @param id identificador do usuário
     * @return {@code true} se removido; {@code false} se não encontrado
     */
    public boolean remover(int id) {
        Usuario usuario = buscar(id);
        if (usuario == null) return false;
        usuarios.remove(usuario);
        salvar();
        return true;
    }
 
    // EDITAR
 
    /**
     * Atualiza nome, CPF e cargo de um {@link Colaborador}.
     * Administradores não têm cargo — só nome e CPF são atualizados para eles.
     *
     * @param id   identificador do usuário
     * @param nome novo nome
     * @param cpf  novo CPF
     * @param cargo novo cargo (ignorado se for Administrador)
     * @return {@code true} se editado; {@code false} se não encontrado
     */
    public boolean editar(int id, String nome, String cpf, String cargo) {
        Usuario usuario = buscar(id);
        if (usuario == null) return false;
 
        usuario.setNome(nome);
        usuario.setCpf(cpf);
 
        if (usuario instanceof Colaborador colaborador) {
            colaborador.setCargo(cargo);
        }
 
        salvar();
        return true;
    }
 
    /**
     * Altera a senha de um usuário após validar a senha atual.
     *
     * @param id          identificador do usuário
     * @param senhaAtual  senha corrente para validação
     * @param novaSenha   nova senha desejada
     * @return {@code true} se alterada; {@code false} se id ou senha incorretos
     */
    public boolean alterarSenha(int id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscar(id);
        if (usuario == null) return false;
        if (!usuario.getSenha().equals(senhaAtual)) return false;
 
        usuario.setSenha(novaSenha);
        salvar();
        return true;
    }
 
    // BUSCA
 
    /**
     * Busca um usuário pelo {@code id}.
     *
     * @param id identificador
     * @return o usuário encontrado, ou {@code null}
     */
    public Usuario buscar(int id) {
        for (Usuario u : usuarios) {
            if (u.getId() == id) return u;
        }
        return null;
    }
 
    /**
     * Busca um usuário pelo {@code login}.
     * Utilizado por {@link AutenticacaoService} no processo de login.
     *
     * @param login login de acesso
     * @return o usuário encontrado, ou {@code null}
     */
    public Usuario buscarPorLogin(String login) {
        for (Usuario u : usuarios) {
            if (u.getLogin().equals(login)) return u;
        }
        return null;
    }
 
    /**
     * Retorna todos os usuários cadastrados (Administradores e Colaboradores).
     *
     * @return cópia defensiva da lista
     */
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarios);
    }
 
    /**
     * Retorna apenas os {@link Colaborador}es (exclui Administradores).
     *
     * @return lista de colaboradores
     */
    public List<Colaborador> listarColaboradores() {
        return usuarios.stream()
                .filter(u -> u instanceof Colaborador)
                .map(u -> (Colaborador) u)
                .collect(Collectors.toList());
    }
 
    // PERSISTÊNCIA

    /**
     * Salva a lista de usuários em {@value #ARQUIVO_USUARIOS}.
     */
    public void salvar() {
        GerenciadorJson.salvar(usuarios, ARQUIVO_USUARIOS);
    }
 
    /**
     * Carrega a lista de usuários de {@value #ARQUIVO_USUARIOS}.
     * Se o arquivo não existir (primeira execução), mantém a lista vazia.
     * Recalcula {@link #proximoId} com base no maior id existente.
     */
    public void carregar() {
        Type tipo = new TypeToken<List<Usuario>>() {}.getType();
        List<Usuario> carregados = GerenciadorJson.carregar(ARQUIVO_USUARIOS, tipo);
 
        if (carregados != null) {
            this.usuarios = carregados;
            this.proximoId = usuarios.stream().mapToInt(Usuario::getId).max().orElse(0) + 1;
        }
    }
}