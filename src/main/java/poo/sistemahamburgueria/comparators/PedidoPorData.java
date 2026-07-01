package poo.sistemahamburgueria.comparators;

import poo.sistemahamburgueria.entidades.Pedido;
import java.util.Comparator;

/**
 * Compara dois {@link Pedido}s pela data/horário de criação (crescente).
 * Utilizado em {@link poo.sistemahamburgueria.services.PedidoService#ordenarPorData()} e
 * {@link poo.sistemahamburgueria.services.RelatoriosService}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class PedidoPorData implements Comparator<Pedido> {
    @Override
    public int compare(Pedido p1, Pedido p2) {
        int cmpData = p1.getDataPedido().compareTo(p2.getDataPedido());
        if (cmpData != 0) return cmpData;
        return p1.getHorarioPedido().compareTo(p2.getHorarioPedido());
    }
}
