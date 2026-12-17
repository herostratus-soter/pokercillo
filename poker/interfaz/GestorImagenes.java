package interfaz;

import javax.swing.ImageIcon;
import datos.BaseDatos;
import datos.RegistroCarta;
import logica.Carta;

// carga las imagenes del juego una sola vez
public class GestorImagenes {

    private static final String CARPETA = "poker/imagenes/";

    private ImageIcon[] cartas = new ImageIcon[64];
    private ImageIcon mesa;
    private ImageIcon reverso;
    private ImageIcon ficha;
    private ImageIcon dealer;

    public GestorImagenes(BaseDatos baseDatos) {
        for (RegistroCarta registro : baseDatos.getCartas()) {
            cartas[registro.codigo()] = new ImageIcon(CARPETA + registro.archivo());
        }

        mesa = new ImageIcon(CARPETA + "mesa.png");
        reverso = new ImageIcon(CARPETA + "reverso.png");
        ficha = new ImageIcon(CARPETA + "ficha.png");
        dealer = new ImageIcon(CARPETA + "dealer.png");
    }

    public ImageIcon getCarta(Carta carta) {
        if (carta == null) {
            return null;
        }
        return cartas[carta.getCodigo()];
    }

    public ImageIcon getMesa() {
        return mesa;
    }

    public ImageIcon getReverso() {
        return reverso;
    }

    public ImageIcon getFicha() {
        return ficha;
    }

    public ImageIcon getDealer() {
        return dealer;
    }
}
