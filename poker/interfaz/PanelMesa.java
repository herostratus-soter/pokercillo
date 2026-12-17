package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logica.Carta;
import logica.Jugada;
import logica.Jugador;
import logica.MotorPartida;

// panel de la mesa de juego con paneles, etiquetas y botones
@SuppressWarnings({"serial", "this-escape"})
public class PanelMesa extends JPanel implements ActionListener {

    private static final Color DORADO = new Color(245, 215, 120);
    private static final Color GRIS = new Color(220, 225, 230);
    private static final Color OSCURO = new Color(15, 30, 24);

    private VentanaPoker ventana;
    private MotorPartida motor;
    private GestorImagenes imagenes;

    private JLabel etiquetaEstado;
    private JPanel panelArriba;
    private JPanel panelAbajo;
    private JPanel panelCartas;
    private JPanel panelPozo;
    private JPanel panelResumen;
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

        setLayout(new BorderLayout());

        JLabel fondo = new JLabel(imagenes.getMesa());
        fondo.setLayout(new BorderLayout());
        add(fondo, BorderLayout.CENTER);

        crearBarraSuperior(fondo);
        crearCentro(fondo);
        crearBarraInferior(fondo);
    }

    private void crearBarraSuperior(JComponent fondo) {
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setBackground(OSCURO);
        barra.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        botonMenu = crearBoton("Menu", 100, 32);
        etiquetaEstado = new JLabel("", SwingConstants.CENTER);
        etiquetaEstado.setFont(new Font("SansSerif", Font.BOLD, 16));
        etiquetaEstado.setForeground(DORADO);

        barra.add(botonMenu, BorderLayout.WEST);
        barra.add(etiquetaEstado, BorderLayout.CENTER);
        fondo.add(barra, BorderLayout.NORTH);
    }

    private void crearCentro(JComponent fondo) {
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        panelArriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        panelArriba.setOpaque(false);
        panelAbajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        panelAbajo.setOpaque(false);

        JPanel medio = new JPanel(new BorderLayout());
        medio.setOpaque(false);

        panelCartas = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        panelCartas.setOpaque(false);

        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        panelPozo = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        panelPozo.setOpaque(false);
        panelResumen = new JPanel();
        panelResumen.setOpaque(false);
        panelResumen.setLayout(new BoxLayout(panelResumen, BoxLayout.Y_AXIS));
        info.add(panelPozo, BorderLayout.NORTH);
        info.add(panelResumen, BorderLayout.CENTER);

        medio.add(panelCartas, BorderLayout.CENTER);
        medio.add(info, BorderLayout.SOUTH);

        centro.add(panelArriba, BorderLayout.NORTH);
        centro.add(medio, BorderLayout.CENTER);
        centro.add(panelAbajo, BorderLayout.SOUTH);
        fondo.add(centro, BorderLayout.CENTER);
    }

    private void crearBarraInferior(JComponent fondo) {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        barra.setBackground(OSCURO);

        botonIgualar = crearBoton("Igualar", 130, 38);
        botonSubir = crearBoton("Subir", 130, 38);
        botonAllIn = crearBoton("All in", 130, 38);
        botonRetirar = crearBoton("Retirarse", 130, 38);
        botonSiguiente = crearBoton("Siguiente mano", 180, 38);

        botonesAccion = new JButton[]{botonIgualar, botonSubir, botonAllIn, botonRetirar};
        for (JButton boton : botonesAccion) {
            barra.add(boton);
        }
        barra.add(botonSiguiente);
        fondo.add(barra, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, int ancho, int alto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));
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

        actualizarMesa();
    }

    private void actualizarMesa() {
        panelArriba.removeAll();
        panelAbajo.removeAll();
        panelCartas.removeAll();
        panelPozo.removeAll();
        panelResumen.removeAll();

        List<Jugador> jugadores = motor.getJugadores();
        int cantidad = jugadores.size();
        int abajo = (cantidad + 1) / 2;
        boolean showdown = motor.getFase().equals(MotorPartida.FASE_SHOWDOWN);

        for (int i = 0; i < cantidad; i++) {
            JPanel caja = crearCajaJugador(i, jugadores.get(i), showdown);
            if (i < abajo) {
                panelAbajo.add(caja);
            } else {
                panelArriba.add(caja);
            }
        }

        List<Carta> comunitarias = motor.getMesa().getCartas();
        for (int i = 0; i < 5; i++) {
            if (i < comunitarias.size()) {
                panelCartas.add(new JLabel(imagenes.getCarta(comunitarias.get(i))));
            } else {
                JLabel vacia = new JLabel();
                vacia.setPreferredSize(new Dimension(90, 126));
                vacia.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60)));
                panelCartas.add(vacia);
            }
        }

        if (!motor.isManoTerminada()) {
            panelPozo.add(new JLabel(imagenes.getFicha()));
            JLabel pozo = new JLabel("Pozo: " + motor.getPozo()
                    + "  (apuesta: " + motor.getApuestaActual() + ")");
            pozo.setFont(new Font("SansSerif", Font.BOLD, 14));
            pozo.setForeground(DORADO);
            panelPozo.add(pozo);
        } else {
            for (String linea : motor.getResumenBotes()) {
                JLabel etiqueta = new JLabel(linea);
                etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));
                etiqueta.setForeground(DORADO);
                etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
                panelResumen.add(etiqueta);
            }
        }

        panelArriba.revalidate();
        panelAbajo.revalidate();
        panelCartas.revalidate();
        panelPozo.revalidate();
        panelResumen.revalidate();
        repaint();
    }

    private JPanel crearCajaJugador(int indice, Jugador jugador, boolean showdown) {
        boolean activo = jugador == motor.getJugadorActual();

        JPanel caja = new JPanel();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setBackground(new Color(15, 35, 27));
        caja.setBorder(BorderFactory.createLineBorder(activo ? DORADO : new Color(90, 100, 95), 2));

        JPanel filaCartas = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        filaCartas.setOpaque(false);
        filaCartas.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (indice == motor.getIndiceRepartidor()) {
            filaCartas.add(new JLabel(imagenes.getDealer()));
        }

        if (!jugador.estaRetirado()) {
            boolean revelar = activo || showdown;
            filaCartas.add(new JLabel(revelar
                    ? imagenes.getCarta(jugador.getMano().getCartaUno())
                    : imagenes.getReverso()));
            filaCartas.add(new JLabel(revelar
                    ? imagenes.getCarta(jugador.getMano().getCartaDos())
                    : imagenes.getReverso()));
        }
        caja.add(filaCartas);

        JLabel nombre = new JLabel(jugador.getNombre());
        nombre.setFont(new Font("SansSerif", Font.BOLD, 13));
        nombre.setForeground(jugador.estaRetirado() ? Color.GRAY : Color.WHITE);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(nombre);

        JLabel info = new JLabel(textoInfo(jugador));
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        info.setForeground(GRIS);
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(info);

        if (showdown) {
            Jugada jugada = motor.getJugadaDe(jugador);
            if (jugada != null) {
                JLabel etiquetaJugada = new JLabel(jugada.getNombre());
                etiquetaJugada.setFont(new Font("SansSerif", Font.BOLD, 12));
                etiquetaJugada.setForeground(DORADO);
                etiquetaJugada.setAlignmentX(Component.CENTER_ALIGNMENT);
                caja.add(etiquetaJugada);
            }
        }

        return caja;
    }

    private String textoInfo(Jugador jugador) {
        if (jugador.estaRetirado()) {
            return "retirado";
        }
        if (jugador.estaAllIn()) {
            return "all in | ap: " + jugador.getApuestaRonda();
        }
        return jugador.getDinero() + " | ap: " + jugador.getApuestaRonda();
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
}
