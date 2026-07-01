package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.entidades.Cliente;
import poo.sistemahamburgueria.entidades.Endereco;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
import poo.sistemahamburgueria.comparators.ClientePorId;
import poo.sistemahamburgueria.comparators.ClientePorNome;
import java.util.Iterator;
import java.util.Comparator;
 
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
 
/**
 * Serviço responsável pelo gerenciamento de {@link Cliente}s.
 *
 * <p>Atende aos requisitos de CRUD completo, ordenação via
 * {@link java.util.Comparator} e atualização dos dados do último pedido
 * (requisito de armazenar identificador e data do último pedido por cliente).
 *
 * <p>Persiste em {@value #ARQUIVO_CLIENTES}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class ClienteService {
 
    private static final String ARQUIVO_CLIENTES = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/clientes.json";
 
    private List<Cliente> clientes;
    private int proximoId;
 
    /**
     * Inicializa o serviço com lista vazia e contador a partir de 1.
     */
    public ClienteService() {
        this.clientes = new ArrayList<>();
        this.proximoId = 1;
    }
 
    // CRUD
 
    /**
     * Cadastra um novo cliente.
     *
     * @param nome      nome completo
     * @param telefone  número de telefone
     * @param endereco  endereço padrão de entrega
     * @return o cliente criado com id gerado automaticamente
     */
    public Cliente incluir(String nome, String telefone, Endereco endereco) {
        Cliente novo = new Cliente(proximoId, nome, telefone, endereco);
        clientes.add(novo);
        proximoId++;
        salvar();
        return novo;
    }
 
    /**
     * Remove um cliente pelo {@code id}.
     *
     * @param id identificador do cliente
     * @return {@code true} se removido; {@code false} se não encontrado
     */
    public boolean remover(int id) {
        Cliente cliente = buscar(id);
        if (cliente == null) return false;
        clientes.remove(cliente);
        salvar();
        return true;
    }
 
    /**
     * Atualiza os dados cadastrais de um cliente.
     *
     * @param id       identificador do cliente
     * @param nome     novo nome
     * @param telefone novo telefone
     * @param endereco novo endereço padrão
     * @return {@code true} se editado; {@code false} se não encontrado
     */
    public boolean editar(int id, String nome, String telefone, Endereco endereco) {
        Cliente cliente = buscar(id);
        if (cliente == null) return false;
 
        cliente.setNome(nome);
        cliente.setTelefone(telefone);
        cliente.setEndereco(endereco);
 
        salvar();
        return true;
    }
 
    // busca
    
    /**
     * Busca um cliente pelo {@code id}.
     *
     * @param id identificador
     * @return o cliente encontrado, ou {@code null}
     */
    public Cliente buscar(int id) {
        for (Cliente c : clientes) {
            if (c.getId() == id) return c;
        }
        return null;
    }
    
    // metodo find "Questão 20"
    public Cliente buscarIterator(Cliente alvo, Comparator<Cliente> comparador) {
        Iterator<Cliente> it = this.clientes.iterator();
        
        while (it.hasNext()) {
            Cliente atual = it.next();
            if (comparador.compare(atual, alvo) == 0) {
                return atual;
            }
        }
        
        return null;
    }
    
 
    /**
     * Retorna todos os clientes cadastrados.
     *
     * @return cópia defensiva da lista
     */
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }
 
    /**
     * Retorna a lista de clientes ordenada alfabeticamente pelo nome.
     * Utiliza {@link ClientePorNome} (implementação de {@link java.util.Comparator}).
     *
     * @return nova lista ordenada por nome
     */
    public List<Cliente> ordenarPorNome() {
        List<Cliente> copia = new ArrayList<>(clientes);
        copia.sort(new ClientePorNome());
        return copia;
    }
 
    /**
     * Retorna a lista de clientes ordenada pelo {@code id} crescente.
     * Utiliza {@link ClientePorId} (implementação de {@link java.util.Comparator}).
     *
     * @return nova lista ordenada por id
     */
    public List<Cliente> ordenarPorId() {
        List<Cliente> copia = new ArrayList<>(clientes);
        copia.sort(new ClientePorId());
        return copia;
    }
 
    // atualização do ultimo pedido do cliente
 
    /**
     * Atualiza o identificador e a data do último pedido realizado pelo cliente.
     *
     * <p>Chamado automaticamente pelo {@link PedidoService} após a confirmação
     * de um novo pedido, atendendo ao requisito de armazenar os dados do
     * último pedido por cliente.
     *
     * @param clienteId identificador do cliente
     * @param pedidoId  identificador do pedido recém-criado
     * @param data      data em que o pedido foi realizado
     */
    public void atualizarUltimoPedido(int clienteId, int pedidoId, LocalDate data) {
        Cliente cliente = buscar(clienteId);
        if (cliente == null) return;
 
        cliente.setUltimoPedidoId(pedidoId);
        cliente.setUltimaDataPedido(data);
        salvar();
    }
 
 
    /** Salva a lista de clientes em {@value #ARQUIVO_CLIENTES}. */
    public void salvar() {
        GerenciadorJson.salvar(clientes, ARQUIVO_CLIENTES);
    }
 
    /**
     * Carrega a lista de clientes de {@value #ARQUIVO_CLIENTES}.
     * Recalcula {@link #proximoId} com base no maior id existente.
     */
    public void carregar() {
        Type tipo = new TypeToken<List<Cliente>>() {}.getType();
        List<Cliente> carregados = GerenciadorJson.carregar(ARQUIVO_CLIENTES, tipo);
 
        if (carregados != null) {
            this.clientes = carregados;
            this.proximoId = clientes.stream()
                    .mapToInt(Cliente::getId)
                    .max().orElse(0) + 1;
        }
    }
}