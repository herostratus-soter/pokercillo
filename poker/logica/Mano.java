package logica;

import java.util.List;
import java.util.ArrayList;

// clase abstracta que guarda las cartas de una mano
public abstract class Mano {

    // lista interna de cartas
    protected List<Carta> cartas = new ArrayList<>();

    // cada mano define su limite y su etiqueta
    public abstract int getMaximoCartas();

    public abstract String getEtiqueta();

    // recibe una carta si todavia hay espacio
    public void recibirCarta(Carta carta) {
        if (carta != null && cartas.size() < getMaximoCartas()) {
            cartas.add(carta);
        }
    }

    // retorna una copia para no modificar la lista interna
    public List<Carta> getCartas() {
        return new ArrayList<>(cartas);
    }

    // deja la mano vacia para una nueva ronda
    public void limpiar() {
        cartas.clear();
    }

    // usa la etiqueta de cada subclase
    @Override
    public String toString() {
        return getEtiqueta() + ": " + cartas;
    }
}
