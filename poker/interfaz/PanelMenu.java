package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import datos.RegistroVictoria;

// menu inicial para configurar jugadores e iniciar la partida
@SuppressWarnings({"serial", "this-escape"})
public class PanelMenu extends JPanel implements ActionListener {

    private VentanaPoker ventana;
    private GestorImagenes imagenes;

    private JSpinner spinnerJugadores;
    private JPanel panelCampos;
    private JTextField[] nombres = new JTextField[0];
    private JTextField[] dineros = new JTextField[0];

    private JButton botonJugar;
    private JButton botonSalir;
    private JLabel historial;

    public PanelMenu(VentanaPoker ventana) {
        this.ventana = ventana;
        this.imagenes = ventana.getImagenes();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // color base del panel por si falta la imagen de fondo
        setBackground(new Color(10, 42, 34));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("POKER DESTILADO");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 56));
        titulo.setForeground(new Color(245, 215, 120));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Texas Hold'em para 2 a 6 jugadores");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitulo.setForeground(new Color(220, 225, 230));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        caja.add(titulo);
        caja.add(Box.createVerticalStrut(6));
        caja.add(subtitulo);
        caja.add(Box.createVerticalStrut(24));

        JPanel filaCantidad = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        filaCantidad.setOpaque(false);
        JLabel etiquetaCantidad = crearEtiqueta("Jugadores:");
        spinnerJugadores = new JSpinner(new SpinnerNumberModel(2, 2, 6, 1));
        spinnerJugadores.setFont(new Font("SansSerif", Font.PLAIN, 18));
        spinnerJugadores.setPreferredSize(new Dimension(75, 34));
        filaCantidad.add(etiquetaCantidad);
        filaCantidad.add(spinnerJugadores);
        caja.add(filaCantidad);
        caja.add(Box.createVerticalStrut(12));

        panelCampos = new JPanel(new GridLayout(0, 3, 12, 8));
        panelCampos.setOpaque(false);
        panelCampos.setMaximumSize(new Dimension(720, 300));
        panelCampos.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(panelCampos);
        caja.add(Box.createVerticalStrut(20));

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        filaBotones.setOpaque(false);
        botonJugar = crearBoton("Jugar");
        botonSalir = crearBoton("Salir");
        filaBotones.add(botonJugar);
        filaBotones.add(botonSalir);
        caja.add(filaBotones);

        historial = new JLabel("");
        historial.setFont(new Font("SansSerif", Font.PLAIN, 15));
        historial.setForeground(new Color(185, 190, 195));
        historial.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(Box.createVerticalStrut(8));
        caja.add(historial);

        centro.add(caja);
        add(centro, BorderLayout.CENTER);

        spinnerJugadores.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent evento) {
                reconstruirCampos();
            }
        });

        reconstruirCampos();
        actualizarHistorial();
    }

    public void actualizarHistorial() {
        List<RegistroVictoria> victorias = ventana.getBaseDatos().getVictorias();
        if (victorias.isEmpty()) {
            historial.setText("Aun no hay partidas guardadas en la base de datos");
            return;
        }

        StringBuilder texto = new StringBuilder("Historial de victorias: ");
        for (int i = 0; i < victorias.size(); i++) {
            if (i > 0) {
                texto.append("  |  ");
            }
            texto.append(victorias.get(i).nombre()).append(": ").append(victorias.get(i).victorias());
        }
        historial.setText(texto.toString());
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 18));
        boton.setBackground(new Color(42, 48, 56));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(170, 48));
        boton.addActionListener(this);
        return boton;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 18));
        etiqueta.setForeground(new Color(235, 238, 240));
        return etiqueta;
    }

    private JTextField crearCampo(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 17));
        campo.setBackground(new Color(30, 34, 40));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(Color.WHITE);
        campo.setBorder(BorderFactory.createLineBorder(new Color(100, 105, 110)));
        return campo;
    }

    private void reconstruirCampos() {
        JTextField[] previosNombres = nombres;
        JTextField[] previosDineros = dineros;

        int cantidad = (Integer) spinnerJugadores.getValue();
        nombres = new JTextField[cantidad];
        dineros = new JTextField[cantidad];

        panelCampos.removeAll();
        panelCampos.add(crearEtiqueta("Jugador"));
        panelCampos.add(crearEtiqueta("Nombre"));
        panelCampos.add(crearEtiqueta("Fichas"));

        for (int i = 0; i < cantidad; i++) {
            String nombre = i < previosNombres.length ? previosNombres[i].getText() : "jugador " + (i + 1);
            String dinero = i < previosDineros.length ? previosDineros[i].getText() : "500";

            nombres[i] = crearCampo(nombre);
            dineros[i] = crearCampo(dinero);

            panelCampos.add(crearEtiqueta(String.valueOf(i + 1)));
            panelCampos.add(nombres[i]);
            panelCampos.add(dineros[i]);
        }

        panelCampos.revalidate();
        panelCampos.repaint();
    }

    private void jugar() {
        List<String> listaNombres = new ArrayList<>();
        int[] listaDineros = new int[nombres.length];

        for (int i = 0; i < nombres.length; i++) {
            String nombre = nombres[i].getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del jugador " + (i + 1) + " esta vacio");
                return;
            }
            for (String existente : listaNombres) {
                if (existente.equalsIgnoreCase(nombre)) {
                    JOptionPane.showMessageDialog(this, "Los nombres deben ser diferentes");
                    return;
                }
            }

            int dinero;
            try {
                dinero = Integer.parseInt(dineros[i].getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "El dinero del jugador " + (i + 1) + " no es un numero");
                return;
            }
            if (dinero < 10 || dinero % 5 != 0) {
                JOptionPane.showMessageDialog(this, "Las fichas iniciales deben ser >= 10 y multiplo de 5");
                return;
            }

            listaNombres.add(nombre);
            listaDineros[i] = dinero;
        }

        ventana.iniciarJuego(listaNombres, listaDineros);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonJugar) {
            jugar();
        } else if (evento.getSource() == botonSalir) {
            ventana.cerrar();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Image fondo = imagenes.getFondoMenu();
        if (fondo != null) {
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);
        }
    }
}
