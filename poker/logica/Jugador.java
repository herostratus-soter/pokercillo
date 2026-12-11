package logica;

public class Jugador {

    // atributos
    private String nombre;
    private ManoJugador mano;
    private int dinero;
    private int apuestaRonda;
    private int apuestaMano;
    private boolean retirado;

    // constructores
    public Jugador(String nombre) {
        this(nombre, 0);
    }

    public Jugador(String nombre, int dinero) {
        this.nombre = nombre;
        this.dinero = dinero;
        this.mano = new ManoJugador();
        this.apuestaRonda = 0;
        this.apuestaMano = 0;
        this.retirado = false;
    }

    // getters
    public String getNombre() {
        return nombre;
    }

    public ManoJugador getMano() {
        return mano;
    }

    public int getDinero() {
        return dinero;
    }

    public int getApuestaRonda() {
        return apuestaRonda;
    }

    // total de fichas que ha puesto en toda la mano, sirve para armar los botes
    public int getApuestaMano() {
        return apuestaMano;
    }

    public boolean estaRetirado() {
        return retirado;
    }

    // esta all in si sigue en la mano y ya aposto todas sus fichas
    public boolean estaAllIn() {
        return !retirado && dinero == 0;
    }

    // metodos de la mano
    public void recibirCarta(Carta carta) {
        mano.recibirCarta(carta);
    }

    public void prepararNuevaMano() {
        mano.limpiar();
        apuestaRonda = 0;
        apuestaMano = 0;
        retirado = false;
    }

    public void reiniciarApuestaRonda() {
        apuestaRonda = 0;
    }

    // retira fichas del jugador y las suma a sus apuestas
    public boolean pagar(int monto) {
        if (monto < 0 || monto > dinero) {
            return false;
        }
        dinero = dinero - monto;
        apuestaRonda = apuestaRonda + monto;
        apuestaMano = apuestaMano + monto;
        return true;
    }

    public void retirarse() {
        retirado = true;
    }

    public void recibirPozo(int monto) {
        if (monto > 0) {
            dinero = dinero + monto;
        }
    }

    @Override
    public String toString() {
        return nombre + " (" + dinero + " fichas) -> " + mano;
    }
}
