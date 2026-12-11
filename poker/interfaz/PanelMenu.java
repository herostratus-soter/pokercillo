package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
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

// menu para crear los jugadores de la partida
@SuppressWarnings({"serial", "this-escape"})
public class PanelMenu extends JPanel implements ActionListener {

    private VentanaPoker ventana;
    private GestorImagenes imagenes;

    private JSpinner spinnerJugadores;
    private JPanel panelCampos;
    private JTextField[] nombres;
    private JTextField[] dineros;

    private JButton botonJugar;
    private JButton botonSalir;

    public PanelMenu(VentanaPoker ventana) {
        this.ventana = ventana;
        this.imagenes = ventana.getImagenes();
        this.nombres = new JTextField[0];
        this.dineros = new JTextField[0];

        setLayout(new BorderLayout());
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel caja = new JPanel();
        caja.setOpaque(false);
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("POKER");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 68));
        titulo.setForeground(new Color(245, 215, 120));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("texas hold'em para jugar en un solo computador");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 20));
        subtitulo.setForeground(new Color(220, 225, 230));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        caja.add(titulo);
        caja.add(Box.createVerticalStrut(6));
        caja.add(subtitulo);
        caja.add(Box.createVerticalStrut(28));

        JPanel filaCantidad = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filaCantidad.setOpaque(false);

        JLabel etiquetaCantidad = new JLabel("jugadores:");
        etiquetaCantidad.setFont(new Font("SansSerif", Font.BOLD, 20));
        etiquetaCantidad.setForeground(Color.WHITE);

        spinnerJugadores = new JSpinner(new SpinnerNumberModel(2, 2, 6, 1));
        spinnerJugadores.setFont(new Font("SansSerif", Font.PLAIN, 18));
        spinnerJugadores.setPreferredSize(new Dimension(80, 36));

        filaCantidad.add(etiquetaCantidad);
        filaCantidad.add(spinnerJugadores);
        caja.add(filaCantidad);
        caja.add(Box.createVerticalStrut(12));

        panelCampos = new JPanel(new GridLayout(0, 3, 12, 8));
        panelCampos.setOpaque(false);
        panelCampos.setMaximumSize(new Dimension(760, 320));
        panelCampos.setAlignmentX(Component.CENTER_ALIGNMENT);
        caja.add(panelCampos);
        caja.add(Box.createVerticalStrut(20));

        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        filaBotones.setOpaque(false);

        botonJugar = crearBoton("jugar");
        botonSalir = crearBoton("salir");

        botonJugar.addActionListener(this);
        botonSalir.addActionListener(this);

        filaBotones.add(botonJugar);
        filaBotones.add(botonSalir);
        caja.add(filaBotones);

        centro.add(caja);
        add(centro, BorderLayout.CENTER);

        spinnerJugadores.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent evento) {
                reconstruirCampos();
            }
        });

        reconstruirCampos();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("SansSerif", Font.BOLD, 20));
        boton.setBackground(new Color(42, 48, 56));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(180, 52));
        return boton;
    }

    // vuelve a crear los campos cuando cambia la cantidad de jugadores
    private void reconstruirCampos() {
        String[] nombresPrevios = leerTextos(nombres);
        String[] dinerosPrevios = leerTextos(dineros);

        int cantidad = (Integer) spinnerJugadores.getValue();
        nombres = new JTextField[cantidad];
        dineros = new JTextField[cantidad];

        panelCampos.removeAll();
        panelCampos.add(etiqueta("jugador"));
        panelCampos.add(etiqueta("nombre"));
        panelCampos.add(etiqueta("fichas"));

        for (int i = 0; i < cantidad; i++) {
            JLabel numero = etiqueta(String.valueOf(i + 1));

            JTextField campoNombre = new JTextField();
            JTextField campoDinero = new JTextField();

            estiloCampo(campoNombre);
            estiloCampo(campoDinero);

            if (i < nombresPrevios.length) {
                campoNombre.setText(nombresPrevios[i]);
            } else {
                campoNombre.setText("jugador " + (i + 1));
            }

            if (i < dinerosPrevios.length) {
                campoDinero.setText(dinerosPrevios[i]);
            } else {
                campoDinero.setText("500");
            }

            nombres[i] = campoNombre;
            dineros[i] = campoDinero;

            panelCampos.add(numero);
            panelCampos.add(campoNombre);
            panelCampos.add(campoDinero);
        }

        panelCampos.revalidate();
        panelCampos.repaint();
    }

    private JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 18));
        etiqueta.setForeground(new Color(235, 238, 240));
        return etiqueta;
    }

    private void estiloCampo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 18));
        campo.setBackground(new Color(30, 34, 40));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(Color.WHITE);
        campo.setBorder(BorderFactory.createLineBorder(new Color(100, 105, 110)));
    }

    // copia el texto de cada campo a un arreglo
    private String[] leerTextos(JTextField[] campos) {
        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            valores[i] = campos[i].getText();
        }
        return valores;
    }

    // valida los datos y comienza la partida
    private void jugar() {
        List<String> listaNombres = new ArrayList<>();
        int[] listaDineros = new int[nombres.length];

        for (int i = 0; i < nombres.length; i++) {
            String nombre = nombres[i].getText().trim();
            if (nombre.length() == 0) {
                JOptionPane.showMessageDialog(this, "el nombre del jugador " + (i + 1) + " esta vacio");
                return;
            }

            for (int j = 0; j < listaNombres.size(); j++) {
                if (listaNombres.get(j).equalsIgnoreCase(nombre)) {
                    JOptionPane.showMessageDialog(this, "los nombres deben ser diferentes");
                    return;
                }
            }

            int dinero;
            try {
                dinero = Integer.parseInt(dineros[i].getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "el dinero del jugador " + (i + 1) + " no es un numero");
                return;
            }

            if (dinero < 10) {
                JOptionPane.showMessageDialog(this, "el dinero minimo es 10 fichas");
                return;
            }

            if (dinero % 5 != 0) {
                JOptionPane.showMessageDialog(this, "el dinero debe ser multiplo de 5");
                return;
            }

            listaNombres.add(nombre);
            listaDineros[i] = dinero;
        }

        ventana.iniciarJuego(listaNombres, listaDineros);
    }

    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == botonJugar) {
            jugar();
        } else if (evento.getSource() == botonSalir) {
            ventana.cerrar();
        }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        Image fondo = imagenes.getFondoMenu();
        if (fondo != null) {
            g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);
        } else {
            GradientPaint degradado = new GradientPaint(
                    0, 0, new Color(10, 45, 35),
                    getWidth(), getHeight(), new Color(5, 20, 25));
            g2.setPaint(degradado);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(20, 85, 65));
            g2.fillOval(-200, getHeight() - 320, getWidth() + 400, 500);
        }
        g2.dispose();
    }
}
