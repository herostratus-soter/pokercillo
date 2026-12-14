package interfaz;

import java.awt.Image;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import datos.BaseDatos;
import datos.RegistroCarta;
import logica.Carta;

// carga las imagenes del juego una sola vez al crear el objeto
// el nombre del archivo de cada carta sale de la base de datos y el
// resto de rutas son fijos; si algo falta queda en null y el panel
// simplemente no lo dibuja
public class GestorImagenes {

    private static final String CARPETA = "poker/imagenes/";

    // una casilla por cada codigo de 6 bits, el codigo de la carta es el indice
    private Image[] cartas = new Image[64];

    private Image mesa;
    private Image reverso;
    private Image ficha;
    private Image dealer;
    private Image fondoMenu;

    public GestorImagenes(BaseDatos baseDatos) {
        // cada carta de la tabla cartas guarda el archivo con su codigo binario
        for (RegistroCarta registro : baseDatos.getCartas()) {
            cartas[registro.codigo()] = cargar(CARPETA + registro.archivo());
        }

        mesa = cargar(CARPETA + "mesa.png");
        reverso = cargar(CARPETA + "reverso.png");
        ficha = cargar(CARPETA + "ficha.png");
        dealer = cargar(CARPETA + "dealer.png");
        fondoMenu = cargar(CARPETA + "fondo_menu.png");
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

    // carga un archivo png; si la ruta es null o el archivo no existe, retorna null
    private Image cargar(String ruta) {
        if (ruta == null) {
            return null;
        }

        File archivo = new File(ruta);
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