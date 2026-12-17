package logica;

// mano de la mesa, guarda las cartas comunitarias
public class ManoMesa extends Mano {

    @Override
    public int getMaximoCartas() {
        return 5;
    }
}
