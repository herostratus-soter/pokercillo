package interfaz;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logica.Carta;
import logica.Jugador;
import logica.MotorPartida;

// panel principal de la mesa de juego
// solo llama a los metodos del motor y dibuja lo que el motor retorna,
// usando las imagenes que cargo GestorImagenes
@SuppressWarnings({"serial", "this-escape"})
public class PanelMesa extends JPanel implements ActionListener {

    private static final Color DORADO = new Color(245, 215, 120);
    private static final Color GRIS_CLARO = new Color(220, 225, 230);

    private VentanaPoker ventana;
    private MotorPartida motor;
    private GestorImagenes imagenes;

    private JLabel etiquetaEstado;
    private JButton botonIgualar;
    private JButton botonSubir;
    private JButton botonAllIn;
    private JButton botonRetirar;
    private JButton[] botonesAccion;
    private JButton botonSiguiente;
    private JButton botonMenu;

    public PanelMesa(VentanaPoker ventana) {
        this.ventana = ventana;
        this.imagenes = ventana.getImagenes();

        // color base del panel por si falta la imagen de la mesa
        setBackground(new Color(8, 30, 24));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

        crearBarras();
    }

    private void crearBarras() {
        JPanel barraSuperior = new JPanel(new BorderLayout(12, 0));
        barraSuperior.setOpaque(false);

        botonMenu = crearBoton("Menu", 120, 38);
        etiquetaEstado = new JLabel("", SwingConstants.CENTER);
        etiquetaEstado.setFont(new Font("SansSerif", Font.BOLD, 18));
        etiquetaEstado.setForeground(DORADO);

        barraSuperior.add(botonMenu, BorderLayout.WEST);
        barraSuperior.add(etiquetaEstado, BorderLayout.CENTER);
        add(barraSuperior, BorderLayout.NORTH);

        JPanel barraInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        barraInferior.setOpaque(false);

        botonIgualar = crearBoton("Igualar", 145, 44);
        botonSubir = crearBoton("Subir", 145, 44);
        botonAllIn = crearBoton("All in", 145, 44);
        botonRetirar = crearBoton("Retirarse", 145, 44);
        botonSiguiente = crearBoton("Siguiente mano", 190, 44);

        botonesAccion = new JButton[]{botonIgualar, botonSubir, botonAllIn, botonRetirar};
        for (JButton boton : botonesAccion) {
            barraInferior.add(boton);
        }
        barraInferior.add(botonSiguiente);
        add(barraInferior, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, int ancho, int alto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 15));
        boton.setBackground(new Color(42, 48, 56));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(ancho, alto));
        boton.addActionListener(this);
        return boton;
    }

    public void iniciarPartida(MotorPartida motor) {
        this.motor = motor;
        motor.iniciarMano();
        continuar();
    }

    private void hacerAccion(Object boton) {
        if (motor == null || motor.getJugadorActual() == null) {
            return;
        }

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
            continuar();
        }
    }

    private boolean pedirSubida() {
        String texto = JOptionPane.showInputDialog(
                this,
                "Subir apuesta total hasta (min " + motor.getMinimoSubida()
                        + ", max " + motor.getMaximoSubida() + ", multiplo de 5):",
                "Subir",
                JOptionPane.QUESTION_MESSAGE);

        if (texto == null) {
            return false;
        }

        int apuesta;
        try {
            apuesta = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Debes escribir un numero entero");
            return false;
        }

        if (!motor.subir(apuesta)) {
            JOptionPane.showMessageDialog(this, motor.getMensaje());
            return false;
        }
        return true;
    }

    // cuando la ronda de apuestas termina se avanza de fase hasta acabar la mano:
    // se reparten flop, turn y river hasta el showdown o hasta quedar un solo jugador
    // si todos estan all in nadie puede actuar y el ciclo reparte todas las fases seguidas
    private void continuar() {
        while (motor.isRondaTerminada()) {
            motor.avanzarFase();
        }
        actualizarEstado();
    }

    private void siguienteMano() {
        if (motor == null) {
            return;
        }
        if (motor.isPartidaTerminada()) {
            ventana.volverAlMenu();
            return;
        }

        motor.siguienteMano();
        if (motor.isPartidaTerminada()) {
            Jugador ganador = motor.getGanadorPartida();
            ventana.getBaseDatos().registrarResultado(ganador.getNombre(), ganador.getDinero());
            JOptionPane.showMessageDialog(this, motor.getMensaje());
            ventana.volverAlMenu();
            return;
        }

        continuar();
    }

    private void actualizarEstado() {
        if (motor == null) {
            return;
        }

        Jugador actual = motor.getJugadorActual();
        if (!motor.isPartidaTerminada() && !motor.isManoTerminada() && actual != null) {
            etiquetaEstado.setText("Fase: " + motor.getFase()
                    + "   |   Turno: " + actual.getNombre()
                    + "   |   Para igualar: " + motor.getFaltante());
        } else {
            etiquetaEstado.setText("Fase: " + motor.getFase() + "   |   " + motor.getMensaje());
        }

        boolean hayMano = !motor.isManoTerminada();
        boolean activo = hayMano && actual != null;

        for (JButton boton : botonesAccion) {
            boton.setVisible(hayMano);
            boton.setEnabled(activo);
        }
        botonSubir.setEnabled(activo && motor.getMaximoSubida() >= motor.getMinimoSubida());
        botonSiguiente.setVisible(!hayMano);
        repaint();
    }

    private void volverAlMenu() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "Volver al menu y perder la partida actual?",
                "Menu",
                JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            ventana.volverAlMenu();
        }
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        Object origen = evento.getSource();
        if (origen == botonSiguiente) {
            siguienteMano();
        } else if (origen == botonMenu) {
            volverAlMenu();
        } else {
            hacerAccion(origen);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double escala = Math.min(getWidth() / 1280.0, getHeight() / 720.0);
        int fuenteEstado = Math.max(12, (int) (15 * escala));
        if (etiquetaEstado.getFont().getSize() != fuenteEstado) {
            etiquetaEstado.setFont(new Font("SansSerif", Font.BOLD, fuenteEstado));
        }

        dibujarMesa(g2);
        if (motor != null) {
            dibujarCartasMesa(g2);
            dibujarJugadores(g2);
            dibujarPozoOResumen(g2);
        }
        g2.dispose();
    }

    private void dibujarMesa(Graphics2D g2) {
        Image mesa = imagenes.getMesa();
        if (mesa != null) {
            g2.drawImage(mesa, 0, 0, getWidth(), getHeight(), null);
        }
    }

    private void dibujarCartasMesa(Graphics2D g2) {
        double escala = Math.min(getWidth() / 1280.0, getHeight() / 720.0);
        int cw = (int) (130 * escala);
        int ch = (int) (180 * escala);
        int gap = (int) (14 * escala);
        int totalAncho = 5 * cw + 4 * gap;
        int x0 = getWidth() / 2 - totalAncho / 2;
        int y = getHeight() / 2 - ch / 2 - (int) (25 * escala);

        List<Carta> comunitarias = motor.getMesa().getCartas();
        for (int i = 0; i < 5; i++) {
            int x = x0 + i * (cw + gap);
            if (i < comunitarias.size()) {
                dibujarCarta(g2, comunitarias.get(i), x, y, cw, ch, false);
            } else {
                // casilla vacia donde aun no se reparte carta
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(x, y, cw, ch, 12, 12);
                g2.setColor(new Color(255, 255, 255, 80));
                g2.drawRoundRect(x, y, cw, ch, 12, 12);
            }
        }
    }

    private void dibujarPozoOResumen(Graphics2D g2) {
        double escala = Math.min(getWidth() / 1280.0, getHeight() / 720.0);
        int cw = (int) (130 * escala);
        int ch = (int) (180 * escala);
        int gap = (int) (14 * escala);
        int anchoCartas = 5 * cw + 4 * gap;
        int yCartas = getHeight() / 2 - ch / 2 - (int) (25 * escala);
        int yMedio = yCartas + ch / 2;
        int derechaCartas = getWidth() / 2 + anchoCartas / 2;

        int fuente = Math.max(11, (int) (12 * escala));
        g2.setFont(new Font("SansSerif", Font.BOLD, fuente));
        FontMetrics fm = g2.getFontMetrics();

        // la apuesta va al lado derecho de las cartas comunitarias, con letra pequena
        if (!motor.isManoTerminada()) {
            String texto = "Pozo: " + motor.getPozo() + "  (apuesta: " + motor.getApuestaActual() + ")";
            Image ficha = imagenes.getFicha();
            int tamFicha = (int) (48 * escala);
            int sep = (int) (8 * escala);
            int icono = ficha != null && motor.getPozo() > 0 ? tamFicha + sep : 0;
            int x = derechaCartas + (int) (30 * escala);
            if (icono > 0) {
                g2.drawImage(ficha, x, yMedio - tamFicha / 2, tamFicha, tamFicha, null);
            }
            g2.setColor(DORADO);
            g2.drawString(texto, x + icono, yMedio + tamFicha / 3);
            return;
        }

        // el resumen de botes ocupa el mismo costado derecho, centrado en las cartas
        List<String> lineas = motor.getResumenBotes();
        if (lineas.isEmpty()) {
            return;
        }

        int anchoMax = 0;
        for (String linea : lineas) {
            anchoMax = Math.max(anchoMax, fm.stringWidth(linea));
        }
        int altoLinea = fm.getHeight();
        int anchoCaja = anchoMax + (int) (16 * escala);
        int altoCaja = lineas.size() * altoLinea + (int) (12 * escala);
        int xCaja = derechaCartas + (int) (30 * escala);
        int yCaja = yMedio - altoCaja / 2;

        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRoundRect(xCaja, yCaja, anchoCaja, altoCaja, 14, 14);
        g2.setColor(DORADO);
        for (int i = 0; i < lineas.size(); i++) {
            int base = yCaja + (int) (6 * escala) + i * altoLinea + fm.getAscent();
            g2.drawString(lineas.get(i), xCaja + (int) (8 * escala), base);
        }
    }

    private void dibujarJugadores(Graphics2D g2) {
        List<Jugador> jugadores = motor.getJugadores();
        int cantidad = jugadores.size();
        double escala = Math.min(getWidth() / 1280.0, getHeight() / 720.0);
        int cw = (int) (98 * escala);
        int ch = (int) (138 * escala);
        int anchoSlot = 2 * cw + 6 + (int) (34 * escala);

        // los impares van abajo: abajo = ceil(n/2), arriba = floor(n/2)
        int abajo = (cantidad + 1) / 2;
        int arriba = cantidad / 2;

        int yArriba = 56 + (int) (2 * escala);
        int yAbajo = getHeight() - 70 - (int) (68 * escala) - (int) (6 * escala) - ch;
        int centro = getWidth() / 2;
        boolean showdown = motor.getFase().equals(MotorPartida.FASE_SHOWDOWN);

        for (int i = 0; i < cantidad; i++) {
            Jugador j = jugadores.get(i);
            boolean enAbajo = i < abajo;
            int fila = enAbajo ? i : i - abajo;
            int tamFila = enAbajo ? abajo : arriba;
            int yCartas = enAbajo ? yAbajo : yArriba;
            int x = centro - (tamFila - 1) * anchoSlot / 2 + fila * anchoSlot;

            boolean activo = j == motor.getJugadorActual();
            boolean revelar = activo || showdown;

            if (!j.estaRetirado()) {
                dibujarCarta(g2, j.getMano().getCartaUno(), x - cw - 3, yCartas, cw, ch, !revelar);
                dibujarCarta(g2, j.getMano().getCartaDos(), x + 3, yCartas, cw, ch, !revelar);
            }

            dibujarCajaJugador(g2, j, activo, showdown, x, yCartas + ch + (int) (6 * escala));

            if (i == motor.getIndiceRepartidor()) {
                Image dealer = imagenes.getDealer();
                if (dealer != null) {
                    int tam = (int) (40 * escala);
                    g2.drawImage(dealer, x - cw - 3 - tam + (int) (10 * escala),
                            yCartas + ch - tam, tam, tam, null);
                }
            }
        }
    }

    private void dibujarCajaJugador(Graphics2D g2, Jugador j, boolean activo, boolean showdown, int x, int py) {
        double escala = Math.min(getWidth() / 1280.0, getHeight() / 720.0);
        int fuente = Math.max(12, (int) (15 * escala));
        boolean conJugada = showdown && motor.getJugadaDe(j) != null;
        int ancho = (int) (210 * escala);
        int alto = (int) ((conJugada ? 68 : 50) * escala);

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(x - ancho / 2, py, ancho, alto, 12, 12);
        g2.setColor(activo ? DORADO : (j.estaRetirado() ? Color.GRAY : GRIS_CLARO));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x - ancho / 2, py, ancho, alto, 12, 12);

        g2.setFont(new Font("SansSerif", Font.BOLD, fuente));
        g2.setColor(Color.WHITE);
        dibujarTextoCentrado(g2, j.getNombre(), x, py + (int) (20 * escala));

        String info = j.estaRetirado() ? "retirado"
                : (j.estaAllIn() ? "all in | ap: " + j.getApuestaRonda()
                        : j.getDinero() + " | ap: " + j.getApuestaRonda());
        g2.setFont(new Font("SansSerif", Font.PLAIN, fuente));
        g2.setColor(GRIS_CLARO);
        dibujarTextoCentrado(g2, info, x, py + (int) (41 * escala));

        if (conJugada) {
            g2.setFont(new Font("SansSerif", Font.BOLD, fuente));
            g2.setColor(DORADO);
            dibujarTextoCentrado(g2, motor.getJugadaDe(j).getNombre(), x, py + (int) (62 * escala));
        }
    }

    // dibuja la carta con su imagen; oculta muestra el reverso
    // si la imagen no existe no se dibuja nada
    private void dibujarCarta(Graphics2D g2, Carta carta, int x, int y, int w, int h, boolean oculta) {
        Image imagen = oculta ? imagenes.getReverso() : imagenes.getCarta(carta);
        if (imagen != null) {
            g2.drawImage(imagen, x, y, w, h, null);
        }
    }

    private void dibujarTextoCentrado(Graphics2D g2, String texto, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, x - fm.stringWidth(texto) / 2, y);
    }
}