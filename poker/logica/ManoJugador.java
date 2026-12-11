package logica;

// mano privada del jugador, tiene dos cartas
public class ManoJugador extends Mano {

    @Override
    public int getMaximoCartas() {
        return 2;
    }

    @Override
    public String getEtiqueta() {
        return "mano privada";
    }

    public Carta getCartaUno() {
        if (cartas.size() > 0) {
            return cartas.get(0);
        }
        return null;
    }

    public Carta getCartaDos() {
        if (cartas.size() > 1) {
            return cartas.get(1);
        }
        return null;
    }
}
