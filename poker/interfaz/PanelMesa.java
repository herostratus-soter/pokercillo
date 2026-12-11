package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import logica.Carta;
import logica.Jugador;
import logica.MotorPartida;

// panel principal de la mesa y las animaciones
@SuppressWarnings({"serial", "this-escape"})
public class PanelMesa extends JPanel implements ActionListener {

    private static final int BASE_ANCHO = 1920;
    private static final int BASE_ALTO = 1080;

    private static final int CARTA_MESA_ANCHO = 150;
    private static final int CARTA_MESA_ALTO = 210;
    private static final int CARTA_JUGADOR_ANCHO = 110;
    private static final int CARTA_JUGADOR_ALTO = 154;

    // colores que se repiten en varios dibujos
    private static final Color DORADO = new Color(245, 215, 120);
    private static final Color GRIS_CLARO = new Color(220, 225, 230);

    private VentanaPoker ventana;
    private MotorPartida motor;
    private GestorImagenes imagenes;
    private ReproductorAudio audio;

    private JButton botonIgualar;
    private JButton botonSubir;
    private JButton botonAllIn;
    private JButton botonRetirar;
    private JButton[] botonesAccion;
    private JButton botonSiguiente;
    private JButton botonMenu;
    private JButton botonSonido;

    private Timer timer;
    private String animacion = "";
    private long inicioAnimacion;
    private long duracionAnimacion;
    private int cartasMesaPrevias;
    private int indiceOrigen = -1;
    private BufferedImage fondoTabla;

    public PanelMesa(VentanaPoker ventana) {
        this.ventana = ventana;
        this.imagenes = ventana.getImagenes();
        this.audio = ventana.getAudio();

        setLayout(null);
        setOpaque(true);

        crearBotones();
        timer = new Timer(25, this);
    }

    private void crearBotones() {
        botonIgualar = crearBoton("igualar");
        botonSubir = crearBoton("subir");
        botonAllIn = crearBoton("all in");
        botonRetirar = crearBoton("retirarse");
        botonSiguiente = crearBoton("siguiente mano");
        botonMenu = crearBoton("menu");
        botonSonido = crearBoton("sonido: si");

        // botones que solo se ven mientras se juega una mano
        botonesAccion = new JButton[]{botonIgualar, botonSubir, botonAllIn, botonRetirar};
        actualizarBotones();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(new Color(42, 48, 56));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.addActionListener(this);
        add(boton);
        return boton;
    }

    public void iniciarPartida(MotorPartida motor) {
        this.motor = motor;
        this.animacion = "";
        this.indiceOrigen = -1;
        this.cartasMesaPrevias = 0;

        motor.iniciarMano();
        audio.efecto("repartir.wav");
        iniciarAnimacion("reparto", 900);
        actualizarBotones();
        repaint();
    }

    public void detener() {
        if (timer != null) {
            timer.stop();
        }
        animacion = "";
    }

    private void iniciarAnimacion(String tipo, int duracion) {
        animacion = tipo;
        inicioAnimacion = System.currentTimeMillis();
        duracionAnimacion = duracion;
        timer.start();
        actualizarBotones();
        repaint();
    }

    private void avanzarAnimacion() {
        if (animacion.length() == 0) {
            timer.stop();
            return;
        }

        if (System.currentTimeMillis() - inicioAnimacion >= duracionAnimacion) {
            repaint();
            timer.stop();
            String tipo = animacion;
            animacion = "";
            terminarAnimacion(tipo);
        } else {
            repaint();
        }
    }

    // al terminar una animacion el juego sigue solo si no hay nadie por actuar
    private void terminarAnimacion(String tipo) {
        if (tipo.equals("ganador")) {
            actualizarBotones();
            repaint();
        } else {
            continuar();
        }
    }

    private double getProgreso() {
        long transcurrido = System.currentTimeMillis() - inicioAnimacion;
        double progreso = transcurrido / (double) duracionAnimacion;
        if (progreso > 1) {
            progreso = 1;
        }
        return progreso;
    }

    // ejecuta sobre el jugador actual la accion del boton que se presiono
    private void hacerAccion(Object boton) {
        Jugador jugador = motor.getJugadorActual();
        if (jugador == null || animacion.length() > 0) {
            return;
        }

        indiceOrigen = motor.getIndiceJugador(jugador);

        boolean hecha;
        if (boton == botonIgualar) {
            hecha = motor.igualar();
        } else if (boton == botonAllIn) {
            hecha = motor.allIn();
        } else if (boton == botonRetirar) {
            hecha = motor.retirarse();
        } else {
            hecha = pedirSubida();
        }

        if (hecha) {
            audio.efecto("ficha.wav");
            iniciarAnimacion("fichas", 350);
        }
    }

    // pregunta el monto de la subida, el motor valida el rango y los multiplos
    private boolean pedirSubida() {
        String texto = JOptionPane.showInputDialog(
                this,
                "subir la apuesta hasta (min " + motor.getMinimoSubida()
                        + ", max " + motor.getMaximoSubida() + ", multiplo de 5):",
                "subir",
                JOptionPane.QUESTION_MESSAGE);

        if (texto == null) {
            return false;
        }

        int apuesta;
        try {
            apuesta = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "debes escribir un numero entero");
            return false;
        }

        if (!motor.subir(apuesta)) {
            JOptionPane.showMessageDialog(this, motor.getMensaje());
            return false;
        }
        return true;
    }

    // decide que sigue despues de una accion o de una animacion
    private void continuar() {
        // con la cola de turnos vacia se pasa a la siguiente fase
        // si todos estan all in esto se repite solo hasta el showdown
        if (motor.isRondaTerminada()) {
            cartasMesaPrevias = motor.getMesa().getCantidadCartas();
            motor.avanzarFase();

            if (!motor.isManoTerminada()) {
                audio.efecto("repartir.wav");
                iniciarAnimacion("mesa", 500);
                return;
            }
        }

        if (motor.isManoTerminada()) {
            audio.efecto("ganar.wav");
            iniciarAnimacion("ganador", 900);
            return;
        }

        actualizarBotones();
        repaint();
    }

    private void siguienteMano() {
        if (motor == null || animacion.length() > 0) {
            return;
        }

        if (motor.isPartidaTerminada()) {
            ventana.volverAlMenu();
            return;
        }

        motor.siguienteMano();

        if (motor.isPartidaTerminada()) {
            JOptionPane.showMessageDialog(this, motor.getMensaje());
            ventana.volverAlMenu();
            return;
        }

        audio.efecto("repartir.wav");
        iniciarAnimacion("reparto", 900);
    }

    private void actualizarBotones() {
        boolean hayMano = motor != null && !motor.isManoTerminada();
        boolean quieto = animacion.length() == 0;
        boolean activo = hayMano && quieto && motor.getJugadorActual() != null;

        for (JButton boton : botonesAccion) {
            boton.setVisible(hayMano);
            boton.setEnabled(activo);
        }

        // solo se puede subir si alcanzan las fichas para la subida minima
        botonSubir.setEnabled(activo && motor.getMaximoSubida() >= motor.getMinimoSubida());
        botonSiguiente.setVisible(motor != null && !hayMano && quieto);
    }

    private void cambiarSonido() {
        audio.alternarSilencio();
        if (audio.isSilencio()) {
            botonSonido.setText("sonido: no");
        } else {
            botonSonido.setText("sonido: si");
        }
    }

    private void volverAlMenu() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "volver al menu y perder la partida actual?",
                "menu",
                JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            ventana.volverAlMenu();
        }
    }

    public void actionPerformed(ActionEvent evento) {
        Object origen = evento.getSource();

        if (origen == timer) {
            avanzarAnimacion();
        } else if (origen == botonSiguiente) {
            siguienteMano();
        } else if (origen == botonMenu) {
            volverAlMenu();
        } else if (origen == botonSonido) {
            cambiarSonido();
        } else {
            hacerAccion(origen);
        }
    }

    public void doLayout() {
        int ancho = (int) (BASE_ANCHO * getEscala());
        int alto = (int) (BASE_ALTO * getEscala());
        int offsetX = (getWidth() - ancho) / 2;
        int offsetY = (getHeight() - alto) / 2;

        ubicar(botonMenu, offsetX, offsetY, 20, 20, 150, 46);
        ubicar(botonSonido, offsetX, offsetY, 1750, 20, 150, 46);
        for (int i = 0; i < botonesAccion.length; i++) {
            ubicar(botonesAccion[i], offsetX, offsetY, 490 + i * 240, 1000, 220, 60);
        }
        ubicar(botonSiguiente, offsetX, offsetY, 840, 1000, 240, 60);
    }

    private void ubicar(JButton boton, int offsetX, int offsetY, int x, int y, int ancho, int alto) {
        double escala = getEscala();
        boton.setBounds(
                offsetX + (int) (x * escala),
                offsetY + (int) (y * escala),
                (int) (ancho * escala),
                (int) (alto * escala));

        int fuente = (int) (18 * escala);
        if (fuente < 10) {
            fuente = 10;
        }
        boton.setFont(new Font("SansSerif", Font.BOLD, fuente));
    }

    private double getEscala() {
        double escalaX = getWidth() / (double) BASE_ANCHO;
        double escalaY = getHeight() / (double) BASE_ALTO;
        return Math.min(escalaX, escalaY);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        double escala = getEscala();
        int ancho = (int) (BASE_ANCHO * escala);
        int alto = (int) (BASE_ALTO * escala);
        int offsetX = (getWidth() - ancho) / 2;
        int offsetY = (getHeight() - alto) / 2;

        g2.translate(offsetX, offsetY);
        g2.scale(escala, escala);

        dibujarMesa(g2);

        if (motor != null) {
            dibujarJuego(g2);
        }

        g2.dispose();
    }

    private void dibujarMesa(Graphics2D g2) {
        Image mesa = imagenes.getMesa();
        if (mesa != null) {
            g2.drawImage(mesa, 0, 0, BASE_ANCHO, BASE_ALTO, null);
            return;
        }

        if (fondoTabla == null) {
            fondoTabla = new BufferedImage(BASE_ANCHO, BASE_ALTO, BufferedImage.TYPE_INT_ARGB);
            Graphics2D dibujo = fondoTabla.createGraphics();
            dibujo.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint fondo = new GradientPaint(
                    0, 0, new Color(8, 35, 28),
                    BASE_ANCHO, BASE_ALTO, new Color(4, 15, 18));
            dibujo.setPaint(fondo);
            dibujo.fillRect(0, 0, BASE_ANCHO, BASE_ALTO);

            dibujo.setColor(new Color(20, 88, 66));
            dibujo.fillOval(120, 150, 1680, 820);

            dibujo.setStroke(new BasicStroke(18));
            dibujo.setColor(new Color(90, 60, 30));
            dibujo.drawOval(120, 150, 1680, 820);

            dibujo.setStroke(new BasicStroke(4));
            dibujo.setColor(new Color(140, 100, 50));
            dibujo.drawOval(145, 175, 1630, 770);
            dibujo.dispose();
        }

        g2.drawImage(fondoTabla, 0, 0, null);
    }

    private void dibujarJuego(Graphics2D g2) {
        dibujarEstado(g2);
        dibujarCartasMesa(g2);
        dibujarPozo(g2);
        dibujarJugadores(g2);

        if (animacion.equals("reparto")) {
            dibujarReparto(g2);
        }

        if (animacion.equals("fichas")) {
            dibujarFichasAccion(g2);
        }

        if (animacion.equals("ganador")) {
            dibujarFichasGanador(g2);
        }

        dibujarResultado(g2);
    }

    private void dibujarEstado(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        g2.setColor(DORADO);
        dibujarTextoCentrado(g2, "fase: " + motor.getFase(), 960, 60);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        g2.setColor(Color.WHITE);

        if (!motor.isPartidaTerminada() && !motor.isManoTerminada()) {
            Jugador actual = motor.getJugadorActual();
            if (actual != null) {
                String linea = "turno de " + actual.getNombre()
                        + " | para igualar: " + motor.getFaltante()
                        + " | pozo: " + motor.getPozo();
                dibujarTextoCentrado(g2, linea, 960, 95);
            }
        }
    }

    private void dibujarCartasMesa(Graphics2D g2) {
        int total = 5;
        int anchoTotal = total * CARTA_MESA_ANCHO + (total - 1) * 14;
        int inicioX = 960 - anchoTotal / 2;
        int y = 455;

        for (int i = 0; i < total; i++) {
            int x = inicioX + i * (CARTA_MESA_ANCHO + 14);
            if (i < motor.getMesa().getCantidadCartas()) {
                int dibujoX = x;
                int dibujoY = y;

                if (animacion.equals("mesa") && i >= cartasMesaPrevias) {
                    double avance = getProgreso();
                    dibujoX = 960 + (int) ((x - 960) * avance);
                    dibujoY = 700 + (int) ((y - 700) * avance);
                }

                Carta carta = motor.getMesa().getCartas().get(i);
                dibujarCarta(g2, carta, dibujoX, dibujoY, CARTA_MESA_ANCHO, CARTA_MESA_ALTO, false);
            } else {
                dibujarRanura(g2, x, y, CARTA_MESA_ANCHO, CARTA_MESA_ALTO);
            }
        }
    }

    private void dibujarRanura(Graphics2D g2, int x, int y, int ancho, int alto) {
        g2.setColor(new Color(255, 255, 255, 25));
        g2.fillRoundRect(x, y, ancho, alto, 18, 18);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, ancho, alto, 18, 18);
    }

    private void dibujarPozo(Graphics2D g2) {
        // al terminar la mano ese espacio lo ocupa el resumen de los botes
        if (motor.isManoTerminada()) {
            return;
        }

        if (motor.getPozo() > 0) {
            dibujarFicha(g2, 900, 670, 52);
        }
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        g2.setColor(new Color(255, 230, 140));
        g2.drawString("pozo: " + motor.getPozo(), 965, 705);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.setColor(new Color(235, 238, 240));
        g2.drawString("apuesta actual: " + motor.getApuestaActual(), 965, 732);
    }

    private void dibujarJugadores(Graphics2D g2) {
        List<Jugador> jugadores = motor.getJugadores();
        int cantidad = jugadores.size();

        for (int i = 0; i < cantidad; i++) {
            Jugador jugador = jugadores.get(i);
            int[] posicion = posicionJugador(i, cantidad);
            int x = posicion[0];
            int y = posicion[1];

            dibujarCartasJugador(g2, jugador, x, y);
            dibujarPanelJugador(g2, jugador, i, x, y);

            if (i == motor.getIndiceRepartidor()) {
                dibujarDealer(g2, x + 125, y - 95);
            }
        }
    }

    private void dibujarCartasJugador(Graphics2D g2, Jugador jugador, int x, int y) {
        if (animacion.equals("reparto")) {
            return;
        }

        boolean activo = jugador == motor.getJugadorActual();
        boolean showdown = motor.getFase().equals(MotorPartida.FASE_SHOWDOWN);
        boolean revelar = activo || showdown;

        Carta cartaUno = jugador.getMano().getCartaUno();
        Carta cartaDos = jugador.getMano().getCartaDos();

        int xUno = xCartaJugador(x, 0);
        int xDos = xCartaJugador(x, 1);
        int yCarta = y - CARTA_JUGADOR_ALTO / 2;

        if (jugador.estaRetirado()) {
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(xUno, yCarta, CARTA_JUGADOR_ANCHO, CARTA_JUGADOR_ALTO, 14, 14);
            g2.fillRoundRect(xDos, yCarta, CARTA_JUGADOR_ANCHO, CARTA_JUGADOR_ALTO, 14, 14);
            return;
        }

        dibujarCarta(g2, cartaUno, xUno, yCarta, CARTA_JUGADOR_ANCHO, CARTA_JUGADOR_ALTO, !revelar);
        dibujarCarta(g2, cartaDos, xDos, yCarta, CARTA_JUGADOR_ANCHO, CARTA_JUGADOR_ALTO, !revelar);
    }

    // calcula la x de la primera (0) o la segunda (1) carta de un jugador
    private int xCartaJugador(int x, int numero) {
        if (numero == 0) {
            return x - CARTA_JUGADOR_ANCHO - 5;
        }
        return x + 5;
    }

    private void dibujarPanelJugador(Graphics2D g2, Jugador jugador, int indice, int x, int y) {
        boolean activo = jugador == motor.getJugadorActual();
        boolean showdown = motor.getFase().equals(MotorPartida.FASE_SHOWDOWN);

        int ancho = 270;
        int alto = 72;
        int px = x - ancho / 2;
        int py = y + 82;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(px, py, ancho, alto, 18, 18);

        if (activo) {
            g2.setColor(DORADO);
        } else if (jugador.estaRetirado()) {
            g2.setColor(new Color(100, 100, 100));
        } else {
            g2.setColor(new Color(180, 190, 200));
        }
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(px, py, ancho, alto, 18, 18);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        dibujarTextoCentrado(g2, jugador.getNombre(), x, py + 25);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(GRIS_CLARO);

        String estado;
        if (jugador.estaRetirado()) {
            estado = "retirado";
        } else if (jugador.estaAllIn() && !motor.isManoTerminada()) {
            estado = "all in | apuesta: " + jugador.getApuestaRonda();
        } else {
            estado = jugador.getDinero() + " fichas | apuesta: " + jugador.getApuestaRonda();
        }
        dibujarTextoCentrado(g2, estado, x, py + 48);

        if (showdown && motor.getJugadaDe(jugador) != null) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(DORADO);
            dibujarTextoCentrado(g2, motor.getJugadaDe(jugador).getNombre(), x, py + 66);
        }
    }

    private void dibujarReparto(Graphics2D g2) {
        List<Jugador> jugadores = motor.getJugadores();
        int cantidad = jugadores.size();
        double avanceGeneral = getProgreso();

        for (int i = 0; i < cantidad; i++) {
            int[] posicion = posicionJugador(i, cantidad);
            int x = posicion[0];
            int y = posicion[1];

            for (int carta = 0; carta < 2; carta++) {
                double inicio = (i * 2 + carta) * 0.025;
                if (inicio > 0.65) {
                    inicio = 0.65;
                }
                double avance = (avanceGeneral - inicio) / (1.0 - inicio);
                if (avance < 0) {
                    continue;
                }
                if (avance > 1) {
                    avance = 1;
                }

                int destinoX = xCartaJugador(x, carta);
                int destinoY = y - CARTA_JUGADOR_ALTO / 2;

                int dibujoX = 960 + (int) ((destinoX - 960) * avance);
                int dibujoY = 700 + (int) ((destinoY - 700) * avance);
                dibujarCarta(g2, null, dibujoX, dibujoY, CARTA_JUGADOR_ANCHO, CARTA_JUGADOR_ALTO, true);
            }
        }
    }

    private void dibujarFichasAccion(Graphics2D g2) {
        if (indiceOrigen < 0 || indiceOrigen >= motor.getJugadores().size()) {
            return;
        }

        int[] posicion = posicionJugador(indiceOrigen, motor.getJugadores().size());
        int inicioX = posicion[0];
        int inicioY = posicion[1] + 40;
        int finX = 925;
        int finY = 695;

        double avance = getProgreso();
        int x = inicioX + (int) ((finX - inicioX) * avance);
        int y = inicioY + (int) ((finY - inicioY) * avance);
        dibujarFicha(g2, x, y, 44);
    }

    private void dibujarFichasGanador(Graphics2D g2) {
        List<Jugador> ganadores = motor.getGanadoresMano();
        if (ganadores.isEmpty()) {
            return;
        }

        double avance = getProgreso();
        for (int i = 0; i < ganadores.size(); i++) {
            int indice = motor.getIndiceJugador(ganadores.get(i));
            if (indice < 0) {
                continue;
            }

            int[] posicion = posicionJugador(indice, motor.getJugadores().size());
            int finX = posicion[0];
            int finY = posicion[1] + 35;
            int x = 925 + (int) ((finX - 925) * avance);
            int y = 695 + (int) ((finY - 695) * avance);
            dibujarFicha(g2, x, y, 44);
        }
    }

    private void dibujarResultado(Graphics2D g2) {
        if (motor.isPartidaTerminada()) {
            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRect(0, 0, BASE_ANCHO, BASE_ALTO);

            g2.setFont(new Font("SansSerif", Font.BOLD, 52));
            g2.setColor(DORADO);
            dibujarTextoCentrado(g2, "fin de la partida", 960, 470);

            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            g2.setColor(Color.WHITE);
            dibujarTextoCentrado(g2, motor.getMensaje(), 960, 540);
            return;
        }

        if (!motor.isManoTerminada()) {
            return;
        }

        if (animacion.equals("fichas") || animacion.equals("ganador")) {
            return;
        }

        // una linea por cada bote: el principal y los paralelos
        List<String> lineas = motor.getResumenBotes();
        if (lineas.isEmpty()) {
            return;
        }

        // si hay muchos botes las lineas se aprietan para caber sobre las cartas de abajo
        int altoLinea = Math.min(26, 80 / lineas.size());

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(510, 672, 900, altoLinea * lineas.size() + 8, 18, 18);
        g2.setColor(DORADO);
        g2.setFont(new Font("SansSerif", Font.BOLD, altoLinea - 6));
        for (int i = 0; i < lineas.size(); i++) {
            dibujarTextoCentrado(g2, lineas.get(i), 960, 672 + altoLinea * (i + 1) - 3);
        }
    }

    private void dibujarCarta(Graphics2D g2, Carta carta, int x, int y, int ancho, int alto, boolean oculta) {
        if (oculta) {
            Image reverso = imagenes.getReverso();
            if (reverso != null) {
                g2.drawImage(reverso, x, y, ancho, alto, null);
            } else {
                g2.setColor(new Color(25, 50, 95));
                g2.fillRoundRect(x, y, ancho, alto, 14, 14);
                g2.setColor(new Color(120, 175, 235));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(x, y, ancho, alto, 14, 14);
                g2.setColor(new Color(60, 100, 160));
                for (int i = 0; i < 4; i++) {
                    g2.drawLine(x + 14, y + 20 + i * 30, x + ancho - 14, y + 20 + i * 30);
                }
            }
            return;
        }

        Image imagen = imagenes.getCarta(carta);
        if (imagen != null) {
            g2.drawImage(imagen, x, y, ancho, alto, null);
            return;
        }

        g2.setColor(new Color(250, 250, 245));
        g2.fillRoundRect(x, y, ancho, alto, 14, 14);
        g2.setColor(new Color(30, 30, 30));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, ancho, alto, 14, 14);

        if (carta == null) {
            return;
        }

        if (carta.esRoja()) {
            g2.setColor(new Color(190, 30, 30));
        } else {
            g2.setColor(new Color(20, 20, 20));
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.drawString(carta.getNombre(), x + 10, y + 30);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g2.drawString(carta.getNombrePalo(), x + 10, y + 50);

        g2.setFont(new Font("SansSerif", Font.BOLD, 36));
        dibujarTextoCentrado(g2, carta.getNombre(), x + ancho / 2, y + alto / 2 + 12);
    }

    private void dibujarFicha(Graphics2D g2, int x, int y, int tamano) {
        Image ficha = imagenes.getFicha();
        if (ficha != null) {
            g2.drawImage(ficha, x, y, tamano, tamano, null);
            return;
        }

        g2.setColor(new Color(220, 165, 45));
        g2.fillOval(x, y, tamano, tamano);
        g2.setColor(new Color(120, 80, 20));
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(x, y, tamano, tamano);
        g2.setColor(new Color(80, 50, 10));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        dibujarTextoCentrado(g2, "5", x + tamano / 2, y + tamano / 2 + 6);
    }

    private void dibujarDealer(Graphics2D g2, int x, int y) {
        Image dealer = imagenes.getDealer();
        if (dealer != null) {
            g2.drawImage(dealer, x, y, 40, 40, null);
            return;
        }

        g2.setColor(new Color(245, 245, 230));
        g2.fillOval(x, y, 40, 40);
        g2.setColor(new Color(40, 40, 40));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(x, y, 40, 40);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        dibujarTextoCentrado(g2, "D", x + 20, y + 27);
    }

    private int[] posicionJugador(int indice, int cantidad) {
        double angulo = Math.toRadians(90 + (360.0 * indice / cantidad));
        int x = 960 + (int) (700 * Math.cos(angulo));
        int y = 540 + (int) (300 * Math.sin(angulo));
        return new int[]{x, y};
    }

    private void dibujarTextoCentrado(Graphics2D g2, String texto, int x, int y) {
        FontMetrics medidas = g2.getFontMetrics();
        int ancho = medidas.stringWidth(texto);
        g2.drawString(texto, x - ancho / 2, y);
    }
}
