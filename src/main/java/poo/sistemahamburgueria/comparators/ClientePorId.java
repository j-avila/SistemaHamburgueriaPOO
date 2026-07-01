package poo.sistemahamburgueria.comparators;

import poo.sistemahamburgueria.entidades.Cliente;
import java.util.Comparator;

/**
 * Compara dois {@link Cliente}s pelo {@code id} (crescente).
 * Utilizado em {@link poo.sistemahamburgueria.services.ClienteService#ordenarPorId()}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */
public class ClientePorId implements Comparator<Cliente> {
    @Override
    public int compare(Cliente c1, Cliente c2) {
        if (c1.getId() < c2.getId()) {
            return -1;
        } else if (c1.getId() > c2.getId()) {
            return 1; 
        } else {
            return 0; 
        }
    }
}