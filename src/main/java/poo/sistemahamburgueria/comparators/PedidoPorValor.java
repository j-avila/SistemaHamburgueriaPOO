package poo.sistemahamburgueria.comparators;

import poo.sistemahamburgueria.entidades.Pedido;
import java.util.Comparator;
 
/**
 * Compara dois {@link Pedido}s pelo valor total (decrescente).
 * Utilizado em {@link poo.sistemahamburgueria.services.PedidoService#ordenarPorValor()}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class PedidoPorValor implements Comparator<Pedido> {
    @Override
    public int compare(Pedido p1, Pedido p2) {
        double v1 = p1.calcularTotal();
        double v2 = p2.calcularTotal();

        if (v1 > v2) {
            return -1; 
        } else if (v1 < v2) {
            return 1; 
        } else {
            return 0;
        }
    }
}