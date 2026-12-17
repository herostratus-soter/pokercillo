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
}
