package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.exceptions.EstoqueInsuficienteException;
import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.jsons.GerenciadorJson;
import poo.sistemahamburgueria.comparators.PedidoPorData;
import poo.sistemahamburgueria.comparators.PedidoPorValor;
 
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
 
/**
 * Serviço central do sistema, responsável pelo ciclo de vida completo
 * dos {@link Pedido}s.
 *
 * <p>Orquestra a interação com {@link EstoqueService} e {@link ClienteService},
 * gerencia a {@link FilaPedidos} (FIFO) e as 3 estações de preparo
 *
 * <p>Mantém {@link #contadorPedidos} como variável {@code static}
 *
 * <p>Persiste pedidos em {@value #ARQUIVO_PEDIDOS} e extratos em
 * {@value #ARQUIVO_EXTRATOS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class PedidoService {
 
    private static final String ARQUIVO_PEDIDOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/pedidos.json";
    private static final String ARQUIVO_EXTRATOS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/extratos.json";
 
    /**
     * Contador estático de pedidos criados desde o início do sistema.
     */
    private static int contadorPedidos = 0;
 
    private List<Pedido> pedidos;
    private List<Extrato> extratos;
    private int proximoId;
 
    /**
     * Fila FIFO para pedidos aguardando estação de preparo.
     */
    private final FilaPedidos fila;
 
    /**
     * Array estático de 3 estações de preparo — tamanho fixo.
     */
    private final Pedido[] estacoes = new Pedido[3];
 
    private final EstoqueService estoqueService;
    private final ClienteService clienteService;
 
    /**
     * Cria o serviço injetando as dependências necessárias.
     *
     * @param estoqueService serviço de estoque para validação e baixa de ingredientes
     * @param clienteService serviço de clientes para atualizar último pedido
     */
    public PedidoService(EstoqueService estoqueService, ClienteService clienteService) {
        this.pedidos = new ArrayList<>();
        this.extratos = new ArrayList<>();
        this.proximoId = 1;
        this.fila = new FilaPedidos();
        this.estoqueService = estoqueService;
        this.clienteService = clienteService;
    }
 
    // REALIZAR PEDIDO
 
    /**
     * Realiza um novo pedido, executando toda a orquestração necessária:
     * <ol>
     *   <li>Valida disponibilidade de estoque.</li>
     *   <li>Cria o objeto {@link Pedido}.</li>
     *   <li>Baixa os ingredientes do estoque.</li>
     *   <li>Atualiza o último pedido do cliente.</li>
     *   <li>Tenta alocar em uma estação livre; se não houver, entra na fila.</li>
     *   <li>Gera o {@link Extrato} correspondente.</li>
     * </ol>
     *
     * @param cliente          cliente que está realizando o pedido
     * @param itens            itens do pedido com produtos e quantidades
     * @param enderecoEntrega  endereço de entrega (pode diferir do cadastro do cliente)
     * @param formaPagamento   forma de pagamento escolhida
     * @return o pedido criado e registrado
     * @throws EstoqueInsuficienteException se não houver ingredientes suficientes
     */
    public Pedido realizarPedido(Cliente cliente, List<ItemPedido> itens,
                                 Endereco enderecoEntrega, FormaPagamento formaPagamento) {
 
        Pedido pedido = new Pedido(proximoId, cliente, itens,
                enderecoEntrega, formaPagamento,
                LocalDate.now(), LocalTime.now(), StatusPedido.NA_FILA);
 
        if (!estoqueService.temEstoque(pedido)) {
            throw new EstoqueInsuficienteException(
                    "Ingredientes insuficientes para realizar o pedido.");
        }
 
        estoqueService.atualizarAposPedido(pedido);
        clienteService.atualizarUltimoPedido(cliente.getId(), pedido.getId(), LocalDate.now());
 
        int estacaoIdx = atribuirEstacao(pedido);
        if (estacaoIdx == -1) {
            fila.enqueue(pedido);
        }
 
        Extrato extrato = gerarExtrato(pedido);
        extratos.add(extrato);
 
        pedidos.add(pedido);
        proximoId++;
        contadorPedidos++;
 
        salvar();
        return pedido;
    }
 
    
    // CANCELAR PEDIDO

    /**
     * Cancela um pedido, retendo 35% do valor e devolvendo os ingredientes
     * ao estoque.
     *
     *
     * @param id identificador do pedido a cancelar
     * @return o {@link Extrato} com o valor retido e o valor devolvido,
     *         ou {@code null} se o pedido não for encontrado
     */
    public Extrato cancelarPedido(int id) {
        Pedido pedido = buscar(id);
        if (pedido == null) return null;
        if (pedido.getStatus() == StatusPedido.CANCELADO) return null;
 
        pedido.setStatus(StatusPedido.CANCELADO);
        estoqueService.devolverIngredientes(pedido);
 
        // Remove da estação de preparo, se estiver alocado
        liberarEstacao(id);
 
        // Promove próximo da fila para a estação liberada
        if (!fila.isEmpty()) {
            Pedido proximo = fila.dequeue();
            atribuirEstacao(proximo);
        }
 
        double totalPago = pedido.calcularTotal();
        double valorRetido = totalPago * 0.35;
        double valorDevolvido = totalPago * 0.65;
 
        Extrato extrato = new Extrato(
                extratos.size() + 1, pedido, totalPago,
                valorRetido, valorDevolvido, LocalDate.now(),
                "Hamburgueria", true);
 
        extratos.add(extrato);
        salvar();
        return extrato;
    }
 
    // REMOVER PEDIDO (operação administrativa)
 
    /**
     * Remove um pedido da lista por correção administrativa.
     * Diferente de {@link #cancelarPedido(int)}, não gera extrato
     * nem aplica retenção — é uma exclusão direta para correção de erros.
     *
     * @param id identificador do pedido
     * @return {@code true} se removido; {@code false} se não encontrado
     */
    public boolean removerPedido(int id) {
        Pedido pedido = buscar(id);
        if (pedido == null) return false;
        pedidos.remove(pedido);
        salvar();
        return true;
    }
 
    // EXTRATO
 
    /**
     * Gera um {@link Extrato} para um pedido concluído normalmente.
     *
     * @param pedido pedido para o qual gerar o extrato
     * @return o extrato gerado
     */
    public Extrato gerarExtrato(Pedido pedido) {
        double total = pedido.calcularTotal();
        return new Extrato(extratos.size() + 1, pedido, total,0.0, 0.0, LocalDate.now(),"Hamburgueria", false);
    }
 
    // ESTAÇÕES DE PREPARO
 
    /**
     * Tenta alocar um pedido em uma estação de preparo livre.
     *
     * @param pedido pedido a alocar
     * @return índice da estação alocada (0, 1 ou 2); {@code -1} se todas ocupadas
     */
    public int atribuirEstacao(Pedido pedido) {
        for (int i = 0; i < estacoes.length; i++) {
            if (estacoes[i] == null) {
                estacoes[i] = pedido;
                pedido.setStatus(StatusPedido.EM_PREPARO);
                return i;
            }
        }
        return -1;
    }
 
    /**
     * Libera a estação de preparo que contém o pedido com o {@code pedidoId} informado.
     * Promovido automaticamente por {@link #cancelarPedido(int)}.
     *
     * @param pedidoId id do pedido a remover da estação
     */
    public void liberarEstacao(int pedidoId) {
        for (int i = 0; i < estacoes.length; i++) {
            if (estacoes[i] != null && estacoes[i].getId() == pedidoId) {
                estacoes[i] = null;
                return;
            }
        }
    }
 
    // BUSCA
 
    /**
     * Busca um pedido pelo {@code id}.
     *
     * @param id identificador
     * @return o pedido encontrado, ou {@code null}
     */
    public Pedido buscar(int id) {
        for (Pedido p : pedidos) {
            if (p.getId() == id) return p;
        }
        return null;
    }
 
    /**
     * Retorna pedidos dentro de um intervalo de datas.
     * Atende ao requisito: "pesquisar pedidos em um determinado intervalo
     * de datas e horários".
     *
     * @param inicio data de início (inclusive)
     * @param fim    data de fim (inclusive)
     * @return lista de pedidos no período
     */
    public List<Pedido> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        List<Pedido> pedidosFiltrados = new ArrayList<>();

        for (Pedido p : pedidos) {
            if (!p.getDataPedido().isBefore(inicio) && !p.getDataPedido().isAfter(fim)) {
                pedidosFiltrados.add(p);
            }
        }
        return pedidosFiltrados;
    }
 
    /**
     * Retorna todos os pedidos de um cliente específico.
     *
     * @param clienteId id do cliente
     * @return lista de pedidos do cliente
     */
    public List<Pedido> buscarPorCliente(int clienteId) {
        return pedidos.stream().filter(p -> p.getCliente().getId() == clienteId).collect(Collectors.toList());
    }
 
    /**
     * Retorna todos os pedidos ordenados por data/horário crescente.
     * Utiliza {@link PedidoPorData}.
     *
     * @return nova lista ordenada por data
     */
    public List<Pedido> ordenarPorData() {
        List<Pedido> copia = new ArrayList<>(pedidos);
        copia.sort(new PedidoPorData());
        return copia;
    }
 
    /**
     * Retorna todos os pedidos ordenados por valor decrescente.
     * Utiliza {@link PedidoPorValor}.
     *
     * @return nova lista ordenada por valor
     */
    public List<Pedido> ordenarPorValor() {
        List<Pedido> copia = new ArrayList<>(pedidos);
        copia.sort(new PedidoPorValor());
        return copia;
    }
 
    /**
     * Retorna todos os pedidos cadastrados.
     *
     * @return cópia defensiva da lista
     */
    public List<Pedido> listarTodos() {
        return new ArrayList<>(pedidos);
    }
 
    /**
     * Retorna todos os extratos gerados.
     *
     * @return cópia da lista de extratos
     */
    public List<Extrato> listarExtratos() {
        return new ArrayList<>(extratos);
    }
 
 
    /**
     * Retorna o total de pedidos criados desde o início do sistema.
     * Método de classe (static) conforme exigido pelo requisito 12.
     *
     * @return quantidade total de instâncias de Pedido criadas
     */
    public static int getContadorPedidos() {
        return contadorPedidos;
    }
 
 
    /** Salva pedidos e extratos em seus respectivos arquivos JSON. */
    public void salvar() {
        GerenciadorJson.salvar(pedidos, ARQUIVO_PEDIDOS);
        GerenciadorJson.salvar(extratos, ARQUIVO_EXTRATOS);
    }
 
    /**
     * Carrega pedidos e extratos dos arquivos JSON.
     * Recalcula {@link #proximoId} e sincroniza {@link #contadorPedidos}.
     */
    public void carregar() {
        Type tipoPedido = new TypeToken<List<Pedido>>() {}.getType();
        Type tipoExtrato = new TypeToken<List<Extrato>>() {}.getType();
 
        List<Pedido> pedidosCarregados = GerenciadorJson.carregar(ARQUIVO_PEDIDOS, tipoPedido);
        List<Extrato> extratosCarregados = GerenciadorJson.carregar(ARQUIVO_EXTRATOS, tipoExtrato);
 
        if (pedidosCarregados != null) {
            this.pedidos = pedidosCarregados;
            this.proximoId = pedidos.stream()
                    .mapToInt(Pedido::getId).max().orElse(0) + 1;
            contadorPedidos = pedidos.size();
        }
 
        if (extratosCarregados != null) {
            this.extratos = extratosCarregados;
        }
    }
}