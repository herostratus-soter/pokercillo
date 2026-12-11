package interfaz;

import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import logica.Carta;

// carga las imagenes del juego una sola vez al crear el objeto
// si una imagen no existe queda en null y el panel dibuja un reemplazo
public class GestorImagenes {

    private static final String CARPETA = "poker/imagenes/";

    // una casilla por cada codigo de 6 bits, el codigo de la carta es el indice
    private Image[] cartas = new Image[64];

    private Image mesa;
    private Image reverso;
    private Image ficha;
    private Image dealer;
    private Image fondoMenu;

    public GestorImagenes() {
        // recorre todos los valores y palos, el archivo se llama como el codigo binario
        for (int valor = 2; valor <= Carta.AS; valor++) {
            for (int palo = 0; palo < 4; palo++) {
                Carta carta = new Carta(valor, palo);
                cartas[carta.getCodigo()] = cargar(carta.getNombreArchivo());
            }
        }

        mesa = cargar("mesa.png");
        reverso = cargar("reverso.png");
        ficha = cargar("ficha.png");
        dealer = cargar("dealer.png");
        fondoMenu = cargar("fondo_menu.png");
    }

    public Image getCarta(Carta carta) {
        if (carta == null) {
            return null;
        }
        return cartas[carta.getCodigo()];
    }

    public Image getMesa() {
        return mesa;
    }

    public Image getReverso() {
        return reverso;
    }

    public Image getFicha() {
        return ficha;
    }

    public Image getDealer() {
        return dealer;
    }

    public Image getFondoMenu() {
        return fondoMenu;
    }

    private Image cargar(String nombre) {
        File archivo = new File(CARPETA + nombre);
        if (!archivo.exists()) {
            return null;
        }
        try {
            return ImageIO.read(archivo);
        } catch (IOException e) {
            return null;
        }
    }
}
