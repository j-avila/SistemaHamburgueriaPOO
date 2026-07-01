package poo.sistemahamburgueria.comparators;

import poo.sistemahamburgueria.entidades.Cliente;
import java.util.Comparator;
 
/**
 * Compara dois {@link Cliente}s alfabeticamente pelo nome (crescente).
 * Utilizado em {@link poo.sistemahamburgueria.services.ClienteService#ordenarPorNome()}.
 *
 * @author José Gabriel Ávila Pimenta
 * @author Renan Azevedo Souza
 */

public class ClientePorNome implements Comparator<Cliente> {
    @Override
    public int compare(Cliente c1, Cliente c2) {

        String nome1 = c1.getNome().toLowerCase();
        String nome2 = c2.getNome().toLowerCase();

        int tamanho1 = nome1.length();
        int tamanho2 = nome2.length();
        
        int menorTamanho = Math.min(tamanho1, tamanho2);

        // Compara caractere por caractere
        for (int i = 0; i < menorTamanho; i++) {
            char letra1 = nome1.charAt(i);
            char letra2 = nome2.charAt(i);

            if (letra1 < letra2) {
                return -1;
            } else if (letra1 > letra2) {
                return 1;
            }
            // Se as letras forem idênticas, o laço continua para a próxima posição
        }

        // Critério de desempate por tamanho
        if (tamanho1 < tamanho2) {
            return -1; 
        } else if (tamanho1 > tamanho2) {
            return 1; 
        } else {
            return 0; 
        }
    }
}