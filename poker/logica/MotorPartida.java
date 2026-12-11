package logica;

import java.util.List;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;

// motor del juego sin consola y sin interfaz grafica
public class MotorPartida {

    // constantes del juego
    public static final int CIEGA_PEQUENA = 5;
    public static final int CIEGA_GRANDE = 10;
    public static final int MIN_JUGADORES = 2;
    public static final int MAX_JUGADORES = 6;

    // fases de la partida
    public static final String FASE_ESPERA = "espera";
    public static final String FASE_PREFLOP = "preflop";
    public static final String FASE_FLOP = "flop";
    public static final String FASE_TURN = "turn";
    public static final String FASE_RIVER = "river";
    public static final String FASE_SHOWDOWN = "showdown";
    public static final String FASE_FIN_MANO = "fin de mano";
    public static final String FASE_FIN_PARTIDA = "fin de partida";

    // atributos
    private List<Jugador> jugadores = new ArrayList<>();
    private ManoMesa mesa = new ManoMesa();
    private Baraja baraja;
    private Queue<Jugador> turnos = new LinkedList<>();

    private List<Jugador> jugadoresShowdown = new ArrayList<>();
    private List<Jugada> jugadasShowdown = new ArrayList<>();
    private List<Jugador> ganadoresMano = new ArrayList<>();
    private List<String> resumenBotes = new ArrayList<>();

    private int pozo;
    private int apuestaActual;
    private int indiceRepartidor;
    private String fase = FASE_ESPERA;
    private String mensaje = "";
    private boolean manoTerminada = true;
    private boolean partidaTerminada = false;
    private Jugador ganadorPartida;

    // constructor
    public MotorPartida() {
    }

    // deja lista una partida nueva con las fichas de cada jugador
    public void configurarPartida(List<String> nombres, int[] dineros) {
        jugadores.clear();
        jugadoresShowdown.clear();
        jugadasShowdown.clear();
        ganadoresMano.clear();
        resumenBotes.clear();
        turnos.clear();
        mesa.limpiar();

        for (int i = 0; i < nombres.size(); i++) {
            jugadores.add(new Jugador(nombres.get(i), dineros[i]));
        }

        pozo = 0;
        apuestaActual = 0;
        indiceRepartidor = 0;
        fase = FASE_ESPERA;
        mensaje = "";
        manoTerminada = true;
        partidaTerminada = false;
        ganadorPartida = null;
    }

    // getters
    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public ManoMesa getMesa() {
        return mesa;
    }

    public int getPozo() {
        return pozo;
    }

    public int getApuestaActual() {
        return apuestaActual;
    }

    public int getIndiceRepartidor() {
        return indiceRepartidor;
    }

    public String getFase() {
        return fase;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isManoTerminada() {
        return manoTerminada;
    }

    public boolean isPartidaTerminada() {
        return partidaTerminada;
    }

    public boolean isRondaTerminada() {
        return !manoTerminada && turnos.isEmpty();
    }

    public Jugador getGanadorPartida() {
        return ganadorPartida;
    }

    public List<Jugador> getGanadoresMano() {
        return new ArrayList<>(ganadoresMano);
    }

    // retorna una linea de texto por cada bote repartido
    public List<String> getResumenBotes() {
        return new ArrayList<>(resumenBotes);
    }

    // retorna el jugador que debe actuar
    public Jugador getJugadorActual() {
        return turnos.peek();
    }

    // calcula las fichas que el jugador actual debe poner para igualar
    public int getFaltante() {
        Jugador jugador = getJugadorActual();
        if (jugador == null) {
            return 0;
        }
        int faltante = apuestaActual - jugador.getApuestaRonda();
        if (faltante > jugador.getDinero()) {
            faltante = jugador.getDinero();
        }
        return faltante;
    }

    // calcula la subida minima permitida
    public int getMinimoSubida() {
        return apuestaActual + CIEGA_GRANDE;
    }

    // calcula la subida maxima: todas las fichas del jugador actual
    public int getMaximoSubida() {
        Jugador jugador = getJugadorActual();
        if (jugador == null) {
            return 0;
        }
        return jugador.getApuestaRonda() + jugador.getDinero();
    }

    // retorna el indice del jugador dentro de la lista
    public int getIndiceJugador(Jugador jugador) {
        return jugadores.indexOf(jugador);
    }

    // retorna la jugada de un jugador en el showdown
    public Jugada getJugadaDe(Jugador jugador) {
        int indice = jugadoresShowdown.indexOf(jugador);
        if (indice < 0) {
            return null;
        }
        return jugadasShowdown.get(indice);
    }

    // inicia una mano nueva
    public void iniciarMano() {
        if (partidaTerminada || jugadores.size() < MIN_JUGADORES) {
            return;
        }

        pozo = 0;
        apuestaActual = 0;
        baraja = new Baraja();
        mesa.limpiar();
        jugadoresShowdown.clear();
        jugadasShowdown.clear();
        ganadoresMano.clear();
        resumenBotes.clear();
        manoTerminada = false;

        for (Jugador jugador : jugadores) {
            jugador.prepararNuevaMano();
        }

        pagarCiegas();
        repartirCartas();
        fase = FASE_PREFLOP;
        prepararRonda(siguienteIndice(getIndiceCiegaGrande()));
        mensaje = "mano nueva";
    }

    // cobra las ciegas pequena y grande
    // si a un jugador no le alcanza, pone lo que tiene y queda all in
    private void pagarCiegas() {
        cobrar(jugadores.get(getIndiceCiegaPequena()), CIEGA_PEQUENA);
        cobrar(jugadores.get(getIndiceCiegaGrande()), CIEGA_GRANDE);
        apuestaActual = CIEGA_GRANDE;
    }

    // calcula el indice de la ciega pequena
    private int getIndiceCiegaPequena() {
        if (jugadores.size() == 2) {
            return indiceRepartidor;
        }
        return siguienteIndice(indiceRepartidor);
    }

    // calcula el indice de la ciega grande
    private int getIndiceCiegaGrande() {
        return siguienteIndice(getIndiceCiegaPequena());
    }

    // reparte dos cartas privadas a cada jugador
    private void repartirCartas() {
        for (int ronda = 1; ronda <= 2; ronda++) {
            for (Jugador jugador : jugadores) {
                jugador.recibirCarta(baraja.tomarCarta());
            }
        }
    }

    // reparte cartas comunitarias a la mesa
    private void repartirMesa(int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            mesa.recibirCarta(baraja.tomarCarta());
        }
    }

    // prepara la cola de una ronda de apuestas
    private void prepararRonda(int indiceInicio) {
        llenarTurnos(indiceInicio, null);
        cerrarRondaSiNadieApuesta();
    }

    // llena la cola en orden circular con los jugadores que pueden apostar
    // no entran los retirados, los que estan all in ni el jugador excluido
    private void llenarTurnos(int indiceInicio, Jugador excluido) {
        turnos.clear();
        int cantidad = jugadores.size();

        for (int i = 0; i < cantidad; i++) {
            Jugador jugador = jugadores.get((indiceInicio + i) % cantidad);
            if (jugador != excluido && !jugador.estaRetirado() && jugador.getDinero() > 0) {
                turnos.offer(jugador);
            }
        }
    }

    // si solo un jugador tiene fichas y no debe nada, no hay con quien apostar
    private void cerrarRondaSiNadieApuesta() {
        if (contarJugadoresConFichas() <= 1 && getFaltante() <= 0) {
            turnos.clear();
        }
    }

    // el jugador actual iguala la apuesta o pasa
    // si no le alcanza para igualar, pone todo lo que tiene y queda all in
    public boolean igualar() {
        if (manoTerminada || turnos.isEmpty()) {
            return false;
        }

        int faltante = getFaltante();
        Jugador jugador = turnos.poll();
        cobrar(jugador, faltante);

        if (faltante <= 0) {
            mensaje = jugador.getNombre() + " pasa";
        } else if (jugador.estaAllIn()) {
            mensaje = jugador.getNombre() + " va all in con " + faltante;
        } else {
            mensaje = jugador.getNombre() + " iguala " + faltante;
        }

        revisarFinRonda();
        return true;
    }

    // el jugador actual sube la apuesta de la ronda hasta el total indicado
    public boolean subir(int apuestaTotal) {
        if (manoTerminada || turnos.isEmpty()) {
            return false;
        }

        Jugador jugador = turnos.peek();
        int maximo = getMaximoSubida();
        int minimo = getMinimoSubida();
        boolean esAllIn = apuestaTotal == maximo;

        if (apuestaTotal > maximo || apuestaTotal <= apuestaActual) {
            mensaje = "la subida debe ser mayor a " + apuestaActual + " y maximo " + maximo;
            return false;
        }

        // un all in puede quedar por debajo del minimo y no ser multiplo de 5
        if (!esAllIn && apuestaTotal < minimo) {
            mensaje = "la subida minima es " + minimo;
            return false;
        }

        if (!esAllIn && apuestaTotal % 5 != 0) {
            mensaje = "la subida debe ser multiplo de 5";
            return false;
        }

        cobrar(jugador, apuestaTotal - jugador.getApuestaRonda());
        apuestaActual = apuestaTotal;

        // todos los demas jugadores con fichas deben responder a la subida
        llenarTurnos(siguienteIndice(jugadores.indexOf(jugador)), jugador);

        mensaje = jugador.getNombre() + " sube a " + apuestaTotal;
        if (esAllIn) {
            mensaje = mensaje + " y va all in";
        }
        revisarFinRonda();
        return true;
    }

    // el jugador actual apuesta todas sus fichas
    public boolean allIn() {
        if (manoTerminada || turnos.isEmpty()) {
            return false;
        }

        int maximo = getMaximoSubida();
        if (maximo > apuestaActual) {
            return subir(maximo);
        }
        // si no alcanza a superar la apuesta, es un igualar con todo
        return igualar();
    }

    // el jugador actual se retira
    public boolean retirarse() {
        if (manoTerminada || turnos.isEmpty()) {
            return false;
        }

        Jugador jugador = turnos.poll();
        jugador.retirarse();
        mensaje = jugador.getNombre() + " se retira";
        revisarFinRonda();
        return true;
    }

    // revisa si la mano o la ronda terminaron despues de una accion
    private void revisarFinRonda() {
        if (contarJugadoresEnMano() <= 1) {
            turnos.clear();
            ganarSinShowdown();
        } else {
            cerrarRondaSiNadieApuesta();
        }
    }

    // avanza a la siguiente fase de la mano
    public boolean avanzarFase() {
        if (manoTerminada || !turnos.isEmpty()) {
            return false;
        }

        if (fase.equals(FASE_RIVER)) {
            showdown();
            return true;
        }

        if (fase.equals(FASE_PREFLOP)) {
            repartirMesa(3);
            fase = FASE_FLOP;
        } else if (fase.equals(FASE_FLOP)) {
            repartirMesa(1);
            fase = FASE_TURN;
        } else if (fase.equals(FASE_TURN)) {
            repartirMesa(1);
            fase = FASE_RIVER;
        } else {
            return false;
        }

        reiniciarApuestasRonda();
        prepararRonda(siguienteIndice(indiceRepartidor));
        mensaje = "se reparte el " + fase;
        return true;
    }

    // reinicia las apuestas de una nueva ronda
    private void reiniciarApuestasRonda() {
        apuestaActual = 0;
        for (Jugador jugador : jugadores) {
            jugador.reiniciarApuestaRonda();
        }
    }

    // resta fichas al jugador y las suma al pozo
    // si el monto es mayor a sus fichas, solo cobra lo que tiene
    private void cobrar(Jugador jugador, int monto) {
        if (monto > jugador.getDinero()) {
            monto = jugador.getDinero();
        }
        if (jugador.pagar(monto)) {
            pozo = pozo + monto;
        }
    }

    // entrega el pozo cuando todos los demas se retiran
    private void ganarSinShowdown() {
        Jugador ganador = null;
        for (Jugador jugador : jugadores) {
            if (!jugador.estaRetirado()) {
                ganador = jugador;
            }
        }

        if (ganador == null) {
            return;
        }

        ganadoresMano.add(ganador);
        mensaje = ganador.getNombre() + " gana " + pozo + " fichas sin showdown";
        resumenBotes.add(mensaje);

        ganador.recibirPozo(pozo);
        pozo = 0;
        fase = FASE_FIN_MANO;
        manoTerminada = true;
    }

    // revela las manos, evalua las jugadas y reparte los botes
    private void showdown() {
        for (Jugador jugador : jugadores) {
            if (!jugador.estaRetirado()) {
                List<Carta> siete = new ArrayList<>();
                siete.addAll(jugador.getMano().getCartas());
                siete.addAll(mesa.getCartas());

                jugadoresShowdown.add(jugador);
                jugadasShowdown.add(Jugada.mejorJugada(siete));
            }
        }

        repartirBotes();

        fase = FASE_SHOWDOWN;
        manoTerminada = true;
        mensaje = resumenBotes.get(0);
    }

    // arma el bote principal y los botes paralelos por niveles de apuesta
    // cada jugador solo puede ganar los botes en los que puso fichas
    private void repartirBotes() {
        int cantidad = jugadores.size();

        // copia de lo que cada jugador puso en la mano, incluidos los retirados
        int[] aportes = new int[cantidad];
        for (int i = 0; i < cantidad; i++) {
            aportes[i] = jugadores.get(i).getApuestaMano();
        }

        int numeroBote = 0;
        while (true) {
            // el nivel es el menor aporte pendiente entre los que siguen en la mano
            int nivel = 0;
            for (int i = 0; i < cantidad; i++) {
                if (!jugadores.get(i).estaRetirado() && aportes[i] > 0) {
                    if (nivel == 0 || aportes[i] < nivel) {
                        nivel = aportes[i];
                    }
                }
            }
            if (nivel == 0) {
                break;
            }

            // cada jugador pone en este bote hasta el nivel
            // los candidatos son los que siguen en la mano y alcanzaron el nivel
            int bote = 0;
            List<Jugador> candidatos = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                if (!jugadores.get(i).estaRetirado() && aportes[i] > 0) {
                    candidatos.add(jugadores.get(i));
                }
                int parte = Math.min(aportes[i], nivel);
                bote = bote + parte;
                aportes[i] = aportes[i] - parte;
            }

            List<Jugador> ganadores = buscarGanadores(candidatos);
            pagarBote(bote, ganadores);
            resumenBotes.add(describirBote(numeroBote, bote, candidatos, ganadores));
            numeroBote++;
        }

        pozo = 0;
    }

    // busca entre los candidatos a los jugadores con la mejor jugada
    private List<Jugador> buscarGanadores(List<Jugador> candidatos) {
        Jugada mejor = null;
        for (Jugador jugador : candidatos) {
            Jugada jugada = getJugadaDe(jugador);
            if (mejor == null || jugada.comparar(mejor) > 0) {
                mejor = jugada;
            }
        }

        List<Jugador> ganadores = new ArrayList<>();
        for (Jugador jugador : candidatos) {
            if (getJugadaDe(jugador).comparar(mejor) == 0) {
                ganadores.add(jugador);
            }
        }
        return ganadores;
    }

    // divide un bote entre sus ganadores, el sobrante va al primero
    private void pagarBote(int bote, List<Jugador> ganadores) {
        int parte = bote / ganadores.size();
        int sobrante = bote % ganadores.size();

        for (int i = 0; i < ganadores.size(); i++) {
            Jugador ganador = ganadores.get(i);
            if (i == 0) {
                ganador.recibirPozo(parte + sobrante);
            } else {
                ganador.recibirPozo(parte);
            }
            if (!ganadoresMano.contains(ganador)) {
                ganadoresMano.add(ganador);
            }
        }
    }

    // arma el texto que explica quien se lleva un bote
    private String describirBote(int numero, int bote, List<Jugador> candidatos, List<Jugador> ganadores) {
        String texto;
        if (numero == 0) {
            texto = "bote principal de " + bote + ": ";
        } else {
            texto = "bote paralelo " + numero + " de " + bote + ": ";
        }

        // con un solo candidato son fichas que nadie mas pudo igualar
        if (candidatos.size() == 1) {
            return texto + "vuelve a " + candidatos.get(0).getNombre();
        }

        String nombres = ganadores.get(0).getNombre();
        for (int i = 1; i < ganadores.size(); i++) {
            nombres = nombres + " y " + ganadores.get(i).getNombre();
        }

        String jugada = getJugadaDe(ganadores.get(0)).getNombre();
        if (ganadores.size() == 1) {
            return texto + "gana " + nombres + " con " + jugada;
        }
        return texto + "empatan " + nombres + " con " + jugada;
    }

    // prepara la siguiente mano o termina la partida
    public void siguienteMano() {
        if (partidaTerminada || !manoTerminada) {
            return;
        }

        indiceRepartidor = siguienteIndice(indiceRepartidor);
        eliminarJugadoresSinDinero();

        if (jugadores.size() < MIN_JUGADORES) {
            partidaTerminada = true;
            fase = FASE_FIN_PARTIDA;
            ganadorPartida = jugadores.get(0);
            mensaje = "gana la partida " + ganadorPartida.getNombre();
            return;
        }

        indiceRepartidor = indiceRepartidor % jugadores.size();
        iniciarMano();
    }

    // elimina a los jugadores que se quedaron sin fichas
    private void eliminarJugadoresSinDinero() {
        for (int i = jugadores.size() - 1; i >= 0; i--) {
            if (jugadores.get(i).getDinero() == 0) {
                jugadores.remove(i);
            }
        }
    }

    // cuenta los jugadores que siguen en la mano
    private int contarJugadoresEnMano() {
        int contador = 0;
        for (Jugador jugador : jugadores) {
            if (!jugador.estaRetirado()) {
                contador++;
            }
        }
        return contador;
    }

    // cuenta los jugadores que siguen en la mano y todavia pueden apostar
    private int contarJugadoresConFichas() {
        int contador = 0;
        for (Jugador jugador : jugadores) {
            if (!jugador.estaRetirado() && jugador.getDinero() > 0) {
                contador++;
            }
        }
        return contador;
    }

    // retorna el indice siguiente de la lista
    private int siguienteIndice(int indice) {
        return (indice + 1) % jugadores.size();
    }
}
