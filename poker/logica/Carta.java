package logica;

// una carta guardada en un solo numero de 6 bits
// los 4 bits de la izquierda son el valor y los 2 de la derecha son el palo
// ejemplo: 111011 es el as (1110) de treboles (11)
public class Carta {

    // valores de las cartas con nombre
    public static final int J = 11;
    public static final int Q = 12;
    public static final int K = 13;
    public static final int AS = 14;

    // nombres de los palos segun sus dos bits: 00, 01, 10 y 11
    private static final String[] NOMBRES_PALOS = {"diamantes", "corazones", "picas", "treboles"};

    // atributo
    private int codigo;

    // constructor: el valor va de 2 a 14 y el palo de 0 a 3
    public Carta(int valor, int palo) {
        this.codigo = (valor << 2) | palo;
    }

    // getters
    public int getCodigo() {
        return codigo;
    }

    // corre los bits dos lugares a la derecha para dejar solo el valor
    public int getValor() {
        return codigo >> 2;
    }

    // se queda solo con los dos bits de la derecha
    public int getPalo() {
        return codigo & 0b11;
    }

    // los palos 00 y 01 son rojos, los palos 10 y 11 son negros
    public boolean esRoja() {
        return getPalo() < 2;
    }

    // retorna el nombre de la carta segun su valor
    public String getNombre() {
        int valor = getValor();
        if (valor == AS) {
            return "As";
        }
        if (valor == J) {
            return "J";
        }
        if (valor == Q) {
            return "Q";
        }
        if (valor == K) {
            return "K";
        }
        return String.valueOf(valor);
    }

    public String getNombrePalo() {
        return NOMBRES_PALOS[getPalo()];
    }

    // retorna el nombre de la imagen: los 6 bits en texto, por ejemplo 111011.png
    public String getNombreArchivo() {
        String bits = Integer.toBinaryString(codigo);
        while (bits.length() < 6) {
            bits = "0" + bits;
        }
        return bits + ".png";
    }

    // permite imprimir la carta de forma legible
    @Override
    public String toString() {
        return getNombre() + " de " + getNombrePalo();
    }
}
