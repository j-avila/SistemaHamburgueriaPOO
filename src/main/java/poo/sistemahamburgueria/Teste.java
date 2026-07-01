package poo.sistemahamburgueria;

import poo.sistemahamburgueria.entidades.*;
import poo.sistemahamburgueria.services.*;
import poo.sistemahamburgueria.comparators.ClientePorId;
import poo.sistemahamburgueria.comparators.ClientePorNome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Teste {

    public static void main(String[] args) {
        System.out.println("Testes da Avaliação - Listas e POO\n");

        ClienteService clienteService = new ClienteService();

        // 2. Criando uma lista local apenas para não quebrar os testes caso o JSON esteja vazio
        List<Cliente> clientesParaTeste = new ArrayList<>();
        clientesParaTeste.add(new Cliente(3, "Carlos Silva", "38999991111", new Endereco("Rua A", "10", "Centro", "Casa")));
        clientesParaTeste.add(new Cliente(1, "Ana Pereira", "38999992222", new Endereco("Rua B", "20", "Bela Vista", "Apt")));
        clientesParaTeste.add(new Cliente(4, "Bruna Costa", "38999993333", new Endereco("Rua C", "30", "Jardins", "Casa")));
        clientesParaTeste.add(new Cliente(2, "Vitor", "38999994444", new Endereco("Rua D", "40", "Centro", "Apt")));

        testeQ18(clientesParaTeste);
        testeQ19(clientesParaTeste);
        testeQ20(clientesParaTeste, clienteService); 
        
        testeQ21();
    }

    // QUESTÃO 18: ITERATOR vs FOREACH
    private static void testeQ18(List<Cliente> clientes) {
        System.out.println("--- Questão 18: Iterator vs For-Each ---");
        
        System.out.println("Com Iterator:");
        Iterator<Cliente> it = clientes.iterator();
        while (it.hasNext()) {
            System.out.println("- " + it.next().getNome());
        }

        System.out.println("\nCom For-Each:");
        for (Cliente c : clientes) {
            System.out.println("- " + c.getNome());
        }
        System.out.println();
    }

    // QUESTÃO 19: COMPARATORS
    private static void testeQ19(List<Cliente> clientes) {
        System.out.println("--- Questão 19: Ordenação ---");

        System.out.println("Ordenando por ID:");
        Collections.sort(clientes, new ClientePorId());
        for (Cliente c : clientes) {
            System.out.println(c.getId() + " - " + c.getNome());
        }

        System.out.println("\nOrdenando por Nome:");
        Collections.sort(clientes, new ClientePorNome());
        for (Cliente c : clientes) {
            System.out.println(c.getId() + " - " + c.getNome());
        }
        System.out.println();
    }

    // QUESTÃO 20: BUSCA COM ITERATOR E COMPARATOR vs BINARY SEARCH
    private static void testeQ20(List<Cliente> listaParaOrdenar, ClienteService clienteService) {
        System.out.println("--- Questão 20: Buscas ---");

        // Cliente exemplo só para usar de alvo na busca (buscando pelo ID 4)
        Cliente alvo = new Cliente(4, "", "", null); 
        ClientePorId compId = new ClientePorId();

        // Usando o método find
        Cliente pesquisa = clienteService.buscarIterator(alvo, compId);
        
        System.out.println("Busca manual (Service) encontrou: " + (pesquisa != null ? pesquisa.getNome() : "Nenhum cliente com ID 4 na lista interna do Service."));

        // Busca Binária
        Collections.sort(listaParaOrdenar, compId); 
        int index = Collections.binarySearch(listaParaOrdenar, alvo, compId);
        
        if (index >= 0) {
            System.out.println("Busca binária (Collections) encontrou no índice " + index + ": " + listaParaOrdenar.get(index).getNome());
        }
        System.out.println();
    }

    // QUESTÃO 21: SIMULAÇÃO DE ATENDIMENTO
    private static void testeQ21() {
        System.out.println("--- Questão 21: Simulação de 10 Atendimentos ---");
        
        EstoqueService estoque = new EstoqueService();
        ClienteService clienteService = new ClienteService();
        PedidoService pedidoService = new PedidoService(estoque, clienteService);

        Produto lanche = new Produto(1, "X-Burguer Clássico", "descrição", 25.0, new ArrayList<>());
        Produto combo = new Produto(2, "Combo Cyberpunk Duplo", "descrição", 45.0, new ArrayList<>());

        for (int i = 1; i <= 10; i++) {
            Cliente c = new Cliente(i, "Cliente Teste " + i, "389999900" + i, new Endereco("Rua " + i, "10", "Centro", ""));
            clienteService.incluir(c.getNome(), c.getTelefone(), c.getEndereco());

            List<ItemPedido> itens = new ArrayList<>();
            if (i % 2 == 0) {
                itens.add(new ItemPedido(combo, 1, new ArrayList<>()));
            } else {
                itens.add(new ItemPedido(lanche, 2, new ArrayList<>()));
            }

            FormaPagamento pag = (i % 3 == 0) ? FormaPagamento.PIX : FormaPagamento.CARTAO_DEBITO;
            Pedido p = pedidoService.realizarPedido(c, itens, c.getEndereco(), pag);

            System.out.print("Pedido ID: " + p.getId() + " | Valor: R$ " + p.calcularTotal() + " -> ");

            if (i == 4 || i == 7) {
                pedidoService.cancelarPedido(p.getId());
                System.out.println("Cancelado.");
            } else {
                p.setStatus(StatusPedido.ENTREGUE);
                pedidoService.gerarExtrato(p);
                System.out.println("Entregue com sucesso.");
            }
        }
    }
}