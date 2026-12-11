package logica;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Queue;
import java.util.LinkedList;

public class Baraja {

    // la baraja es una cola: la primera carta que entra es la primera que se reparte
    private Queue<Carta> cartas = new LinkedList<>();

    // constructor
    public Baraja() {
        construirCartas();
    }

    // genera las 52 cartas, las mezcla y las pone en la cola
    private void construirCartas() {
        List<Carta> lista = new ArrayList<>();
        for (int valor = 2; valor <= Carta.AS; valor++) {
            for (int palo = 0; palo < 4; palo++) {
                lista.add(new Carta(valor, palo));
            }
        }

        Collections.shuffle(lista);

        for (Carta carta : lista) {
            cartas.offer(carta);
        }
    }

    // entrega la carta del frente de la cola, o null si no quedan cartas
    public Carta tomarCarta() {
        return cartas.poll();
    }

    // getter
    public int getCantidadCartas() {
        return cartas.size();
    }
}
