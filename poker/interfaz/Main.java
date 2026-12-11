package interfaz;

import javax.swing.SwingUtilities;

// punto de entrada de la interfaz grafica
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                VentanaPoker ventana = new VentanaPoker();
                ventana.iniciar();
            }
        });
    }
}
