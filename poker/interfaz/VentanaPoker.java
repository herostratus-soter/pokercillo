package interfaz;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import datos.BaseDatos;
import logica.MotorPartida;

// ventana principal y cambio entre menu y mesa
@SuppressWarnings({"serial", "this-escape"})
public class VentanaPoker extends JFrame {

    private CardLayout tarjetas;
    private JPanel contenedor;
    private PanelMenu menu;
    private PanelMesa mesa;
    private GestorImagenes imagenes;
    private BaseDatos baseDatos;

    public VentanaPoker() {
        setTitle("Poker Destilado");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 600));
        setSize(1280, 720);
        setLocationRelativeTo(null);

        baseDatos = new BaseDatos();
        imagenes = new GestorImagenes(baseDatos);

        tarjetas = new CardLayout();
        contenedor = new JPanel(tarjetas);

        menu = new PanelMenu(this);
        mesa = new PanelMesa(this);

        contenedor.add(menu, "menu");
        contenedor.add(mesa, "mesa");
        setContentPane(contenedor);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                cerrar();
            }
        });
    }

    public void iniciar() {
        setExtendedState(MAXIMIZED_BOTH);
        setVisible(true);
    }

    public void iniciarJuego(List<String> nombres, int[] dineros) {
        MotorPartida motor = new MotorPartida();
        motor.configurarPartida(nombres, dineros);

        tarjetas.show(contenedor, "mesa");
        mesa.iniciarPartida(motor);
    }

    public void volverAlMenu() {
        menu.actualizarHistorial();
        tarjetas.show(contenedor, "menu");
    }

    public GestorImagenes getImagenes() {
        return imagenes;
    }

    public BaseDatos getBaseDatos() {
        return baseDatos;
    }

    public void cerrar() {
        dispose();
        System.exit(0);
    }
}
