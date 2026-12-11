package interfaz;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import logica.MotorPartida;

// ventana principal y cambio entre menu y mesa
@SuppressWarnings({"serial", "this-escape"})
public class VentanaPoker extends JFrame {

    private CardLayout tarjetas;
    private JPanel contenedor;
    private PanelMenu menu;
    private PanelMesa mesa;
    private ReproductorAudio audio;
    private GestorImagenes imagenes;

    public VentanaPoker() {
        setTitle("poker");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 576));
        setSize(1280, 720);
        setLocationRelativeTo(null);

        audio = new ReproductorAudio();
        imagenes = new GestorImagenes();

        tarjetas = new CardLayout();
        contenedor = new JPanel(tarjetas);

        menu = new PanelMenu(this);
        mesa = new PanelMesa(this);

        contenedor.add(menu, "menu");
        contenedor.add(mesa, "mesa");
        setContentPane(contenedor);

        instalarTeclas();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent evento) {
                cerrar();
            }
        });
    }

    public void iniciar() {
        setVisible(true);
        entrarPantallaCompleta();
    }

    public void iniciarJuego(List<String> nombres, int[] dineros) {
        MotorPartida motor = new MotorPartida();
        motor.configurarPartida(nombres, dineros);

        tarjetas.show(contenedor, "mesa");
        mesa.iniciarPartida(motor);
        audio.iniciarAmbiente();
    }

    public void volverAlMenu() {
        mesa.detener();
        audio.detenerAmbiente();
        tarjetas.show(contenedor, "menu");
        menu.requestFocusInWindow();
    }

    public ReproductorAudio getAudio() {
        return audio;
    }

    public GestorImagenes getImagenes() {
        return imagenes;
    }

    public void cerrar() {
        mesa.detener();
        audio.detenerAmbiente();
        dispose();
        System.exit(0);
    }

    private void instalarTeclas() {
        InputMap entrada = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getRootPane().getActionMap();

        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "pantalla");
        acciones.put("pantalla", new AbstractAction() {
            public void actionPerformed(ActionEvent evento) {
                alternarPantallaCompleta();
            }
        });

        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "salirPantalla");
        acciones.put("salirPantalla", new AbstractAction() {
            public void actionPerformed(ActionEvent evento) {
                salirPantallaCompleta();
            }
        });
    }

    // retorna el monitor principal
    private GraphicsDevice getPantalla() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    }

    private void entrarPantallaCompleta() {
        GraphicsDevice dispositivo = getPantalla();

        if (dispositivo.isFullScreenSupported()) {
            dispositivo.setFullScreenWindow(this);
        } else {
            setExtendedState(MAXIMIZED_BOTH);
        }
    }

    private void alternarPantallaCompleta() {
        if (getPantalla().getFullScreenWindow() == this) {
            salirPantallaCompleta();
        } else {
            entrarPantallaCompleta();
        }
    }

    private void salirPantallaCompleta() {
        GraphicsDevice dispositivo = getPantalla();

        if (dispositivo.getFullScreenWindow() == this) {
            dispositivo.setFullScreenWindow(null);
            setSize(1280, 720);
            setLocationRelativeTo(null);
        }
    }
}
