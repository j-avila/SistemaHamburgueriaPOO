package poo.sistemahamburgueria.services;

import com.google.gson.reflect.TypeToken;
import poo.sistemahamburgueria.exceptions.MotoqueirosInsuficientesException;
import poo.sistemahamburgueria.entidades.Motoqueiro;
import poo.sistemahamburgueria.entidades.Pedido;
import poo.sistemahamburgueria.entidades.StatusPedido;
import poo.sistemahamburgueria.jsons.GerenciadorJson;

 
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
 
/**
 * Serviço responsável pelo gerenciamento de entregas e motoqueiros.
 *
 * <p>Garante o mínimo de {@value #MIN_MOTOQUEIROS} motoqueiros ativos
 * conforme exigido pelo enunciado, aloca motoqueiros por bairro de atendimento
 * e registra a conclusão de entregas via confirmação do colaborador.
 *
 * <p>Persiste em {@value #ARQUIVO_MOTOQUEIROS}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class EntregaService {
 
    private static final String ARQUIVO_MOTOQUEIROS = "/home/jose/NetBeansProjects/sistemaHamburgueria/data/motoqueiros.json";
 
    /**
     * Mínimo de motoqueiros que devem estar ativos simultaneamente.
     * {@code static final} pois é uma regra de negócio imutável do sistema.
     */
    private static final int MIN_MOTOQUEIROS = 5;
 
    private List<Motoqueiro> motoqueiros;
    private int proximoId;
 
    private final PedidoService pedidoService;
 
    /**
     * Cria o serviço injetando a dependência de pedidos.
     *
     * @param pedidoService serviço de pedidos para atualizar status na confirmação
     */
    public EntregaService(PedidoService pedidoService) {
        this.motoqueiros = new ArrayList<>();
        this.proximoId = 1;
        this.pedidoService = pedidoService;
    }
 
    // CRUD MOTOQUEIRO
 
    /**
     * Cadastra um novo motoqueiro no sistema.
     *
     * @param nome             nome completo
     * @param telefone         número de contato (WhatsApp)
     * @param bairrosAtendidos lista de bairros que este motoqueiro cobre
     * @return o motoqueiro criado
     */
    public Motoqueiro incluirMotoqueiro(String nome, String telefone,
                                        List<String> bairrosAtendidos) {
        Motoqueiro novo = new Motoqueiro(proximoId, nome, telefone, bairrosAtendidos);
        motoqueiros.add(novo);
        proximoId++;
        salvar();
        return novo;
    }
 
    /**
     * Remove um motoqueiro pelo {@code id}.
     *
     * <p>Valida que a remoção não resultará em menos de
     * {@value #MIN_MOTOQUEIROS} motoqueiros disponíveis.
     *
     * @param id identificador do motoqueiro
     * @return {@code true} se removido; {@code false} se não encontrado
     * @throws MotoqueirosInsuficientesException se a remoção violar o mínimo
     */
    public boolean removerMotoqueiro(int id) {
        Motoqueiro moto = buscarMotoqueiro(id);
        if (moto == null) return false;
 
        long disponiveis = motoqueiros.stream()
                .filter(Motoqueiro::isDisponivel).count();
 
        if (disponiveis - 1 < MIN_MOTOQUEIROS) {
            throw new MotoqueirosInsuficientesException("Remoção não permitida: o sistema exige no mínimo " + MIN_MOTOQUEIROS + " motoqueiros disponíveis.");
        }
 
        motoqueiros.remove(moto);
        salvar();
        return true;
    }
 
    // BUSCA
    
    /**
     * Busca um motoqueiro pelo {@code id}.
     *
     * @param id identificador
     * @return o motoqueiro encontrado, ou {@code null}
     */
    public Motoqueiro buscarMotoqueiro(int id) {
        for (Motoqueiro m : motoqueiros) {
            if (m.getId() == id) return m;
        }
        return null;
    }
 
    /**
     * Retorna todos os motoqueiros cadastrados.
     *
     * @return cópia defensiva da lista
     */
    public List<Motoqueiro> listarMotoqueiros() {
        return new ArrayList<>(motoqueiros);
    }
 
    /**
     * Retorna apenas os motoqueiros disponíveis (não em entrega no momento).
     *
     * @return lista de motoqueiros disponíveis
     */
    public List<Motoqueiro> listarDisponiveis() {
        return motoqueiros.stream().filter(Motoqueiro::isDisponivel).collect(Collectors.toList());
    }
 
    /**
     * Retorna os motoqueiros que atendem um determinado bairro.
     *
     * @param bairro nome do bairro
     * @return lista de motoqueiros que cobrem o bairro
     */
    public List<Motoqueiro> buscarPorBairro(String bairro) {
        return motoqueiros.stream().filter(m -> m.atendeBairro(bairro)).collect(Collectors.toList());
    }
 
    // ALOCAÇÃO 
 
    /**
     * Aloca um motoqueiro disponível para entregar um pedido.
     *
     * <p>Busca automaticamente um motoqueiro disponível que atenda
     * o bairro do endereço de entrega do pedido.
     *
     * @param pedido pedido a ser entregue
     * @return o motoqueiro alocado
     * @throws IllegalStateException se não houver motoqueiro disponível para o bairro
     */
    public Motoqueiro alocarParaEntrega(Pedido pedido) {
        String bairro = pedido.getEnderecoEntrega().getBairro();
 
        Motoqueiro moto = motoqueiros.stream().filter(Motoqueiro::isDisponivel).filter(m -> m.atendeBairro(bairro)).findFirst()
                                     .orElseThrow(() -> new IllegalStateException("Nenhum motoqueiro disponível para o bairro: " + bairro));
 
        moto.setDisponivel(false);
        salvar();
        return moto;
    }
 
    /**
     * Confirma a conclusão de uma entrega.
     *
     * <p>Chamado pelo colaborador após o motoqueiro avisar via WhatsApp.
     * Atualiza o status do pedido para {@link StatusPedido#ENTREGUE}
     * e libera o motoqueiro para novas entregas.
     *
     * @param pedidoId    id do pedido entregue
     * @param motoqueiroId id do motoqueiro que realizou a entrega
     */
    public void confirmarEntrega(int pedidoId, int motoqueiroId) {
        Pedido pedido = pedidoService.buscar(pedidoId);
        if (pedido != null) {
            pedido.setStatus(StatusPedido.ENTREGUE);
        }
 
        Motoqueiro moto = buscarMotoqueiro(motoqueiroId);
        if (moto != null) {
            moto.setDisponivel(true);
        }
 
        pedidoService.salvar();
        salvar();
    }
 

    /** Salva a lista de motoqueiros em {@value #ARQUIVO_MOTOQUEIROS}. */
    public void salvar() {
        GerenciadorJson.salvar(motoqueiros, ARQUIVO_MOTOQUEIROS);
    }
 
    /**
     * Carrega a lista de motoqueiros de {@value #ARQUIVO_MOTOQUEIROS}.
     * Recalcula {@link #proximoId} com base no maior id existente.
     */
    public void carregar() {
        Type tipo = new TypeToken<List<Motoqueiro>>() {}.getType();
        List<Motoqueiro> carregados = GerenciadorJson.carregar(ARQUIVO_MOTOQUEIROS, tipo);
 
        if (carregados != null) {
            this.motoqueiros = carregados;
            this.proximoId = motoqueiros.stream()
                    .mapToInt(Motoqueiro::getId)
                    .max().orElse(0) + 1;
        }
    }
}