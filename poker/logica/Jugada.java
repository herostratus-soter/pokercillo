package logica;

import java.util.List;
import java.util.ArrayList;

// evalua una mano de poker y permite comparar dos jugadas
public class Jugada {

    // categorias de menor a mayor
    public static final int CARTA_ALTA = 1;
    public static final int PAREJA = 2;
    public static final int DOBLE_PAREJA = 3;
    public static final int TRIO = 4;
    public static final int ESCALERA = 5;
    public static final int COLOR = 6;
    public static final int FULL = 7;
    public static final int POKER = 8;
    public static final int ESCALERA_COLOR = 9;
    public static final int ESCALERA_REAL = 10;

    // atributos
    private int tipo;
    private String nombre;
    private List<Carta> cartas;
    private int[] desempate;

    // constructor
    private Jugada(int tipo, String nombre, List<Carta> cartas, int[] desempate) {
        this.tipo = tipo;
        this.nombre = nombre;
        this.cartas = new ArrayList<>(cartas);
        this.desempate = desempate;
    }

    // getters
    public int getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Carta> getCartas() {
        return new ArrayList<>(cartas);
    }

    public int[] getDesempate() {
        return desempate.clone();
    }

    // busca la mejor jugada entre cinco o mas cartas
    public static Jugada mejorJugada(List<Carta> cartas) {
        if (cartas == null || cartas.size() < 5) {
            return null;
        }

        Jugada mejor = null;
        int total = cartas.size();

        for (int a = 0; a < total - 4; a++) {
            for (int b = a + 1; b < total - 3; b++) {
                for (int c = b + 1; c < total - 2; c++) {
                    for (int d = c + 1; d < total - 1; d++) {
                        for (int e = d + 1; e < total; e++) {
                            List<Carta> cinco = new ArrayList<>();
                            cinco.add(cartas.get(a));
                            cinco.add(cartas.get(b));
                            cinco.add(cartas.get(c));
                            cinco.add(cartas.get(d));
                            cinco.add(cartas.get(e));

                            Jugada actual = evaluarCinco(cinco);
                            if (mejor == null || actual.comparar(mejor) > 0) {
                                mejor = actual;
                            }
                        }
                    }
                }
            }
        }
        return mejor;
    }

    // evalua exactamente cinco cartas
    private static Jugada evaluarCinco(List<Carta> cartas) {
        int[] valores = new int[5];
        int[] cuenta = new int[15];

        for (int i = 0; i < 5; i++) {
            // el valor se saca de los bits altos de la carta
            int valor = cartas.get(i).getValor();
            valores[i] = valor;
            cuenta[valor]++;
        }
        ordenar(valores);

        // revisa si todas las cartas son del mismo palo
        // el palo solo se compara por igualdad, no tiene jerarquia
        boolean color = true;
        int palo = cartas.get(0).getPalo();
        for (int i = 1; i < 5; i++) {
            if (cartas.get(i).getPalo() != palo) {
                color = false;
            }
        }

        // revisa si los valores son una escalera
        boolean escalera = false;
        int alto = 0;
        boolean distintos = true;
        for (int i = 0; i < 4; i++) {
            if (valores[i] == valores[i + 1]) {
                distintos = false;
            }
        }
        if (distintos) {
            if (valores[4] - valores[0] == 4) {
                escalera = true;
                alto = valores[4];
            } else if (valores[0] == 2 && valores[1] == 3 && valores[2] == 4
                    && valores[3] == 5 && valores[4] == Carta.AS) {
                // escalera baja: el as cuenta como uno
                escalera = true;
                alto = 5;
            }
        }

        // cuenta los grupos de cartas iguales
        int cuatro = 0;
        int trio = 0;
        int[] parejas = new int[2];
        int cantidadParejas = 0;
        for (int valor = Carta.AS; valor >= 2; valor--) {
            if (cuenta[valor] == 4) {
                cuatro = valor;
            } else if (cuenta[valor] == 3) {
                trio = valor;
            } else if (cuenta[valor] == 2) {
                if (cantidadParejas < 2) {
                    parejas[cantidadParejas] = valor;
                }
                cantidadParejas++;
            }
        }

        int tipo;
        String nombre;
        int[] desempate;

        if (color && escalera && alto == Carta.AS) {
            tipo = ESCALERA_REAL;
            nombre = "escalera real";
            desempate = new int[]{alto};
        } else if (color && escalera) {
            tipo = ESCALERA_COLOR;
            nombre = "escalera de color";
            desempate = new int[]{alto};
        } else if (cuatro > 0) {
            tipo = POKER;
            nombre = "poker";
            desempate = new int[2];
            desempate[0] = cuatro;
            llenarKickers(cuenta, desempate, 1);
        } else if (trio > 0 && cantidadParejas > 0) {
            tipo = FULL;
            nombre = "full";
            desempate = new int[]{trio, parejas[0]};
        } else if (color) {
            tipo = COLOR;
            nombre = "color";
            desempate = valoresDescendentes(valores);
        } else if (escalera) {
            tipo = ESCALERA;
            nombre = "escalera";
            desempate = new int[]{alto};
        } else if (trio > 0) {
            tipo = TRIO;
            nombre = "trio";
            desempate = new int[3];
            desempate[0] = trio;
            llenarKickers(cuenta, desempate, 1);
        } else if (cantidadParejas == 2) {
            tipo = DOBLE_PAREJA;
            nombre = "doble pareja";
            desempate = new int[3];
            desempate[0] = parejas[0];
            desempate[1] = parejas[1];
            llenarKickers(cuenta, desempate, 2);
        } else if (cantidadParejas == 1) {
            tipo = PAREJA;
            nombre = "pareja";
            desempate = new int[4];
            desempate[0] = parejas[0];
            llenarKickers(cuenta, desempate, 1);
        } else {
            tipo = CARTA_ALTA;
            nombre = "carta alta";
            desempate = valoresDescendentes(valores);
        }

        return new Jugada(tipo, nombre, cartas, desempate);
    }

    // compara esta jugada con otra, retorna 1 si gana, -1 si pierde y 0 si empata
    public int comparar(Jugada otra) {
        if (otra == null) {
            return 1;
        }
        if (tipo > otra.tipo) {
            return 1;
        }
        if (tipo < otra.tipo) {
            return -1;
        }

        int limite = desempate.length;
        if (otra.desempate.length < limite) {
            limite = otra.desempate.length;
        }
        for (int i = 0; i < limite; i++) {
            if (desempate[i] > otra.desempate[i]) {
                return 1;
            }
            if (desempate[i] < otra.desempate[i]) {
                return -1;
            }
        }
        return 0;
    }

    // ordena cinco valores de menor a mayor
    private static void ordenar(int[] valores) {
        for (int i = 1; i < valores.length; i++) {
            int actual = valores[i];
            int j = i - 1;
            while (j >= 0 && valores[j] > actual) {
                valores[j + 1] = valores[j];
                j--;
            }
            valores[j + 1] = actual;
        }
    }

    // convierte una lista ascendente en una lista descendente
    private static int[] valoresDescendentes(int[] valores) {
        int[] resultado = new int[valores.length];
        for (int i = 0; i < valores.length; i++) {
            resultado[i] = valores[valores.length - 1 - i];
        }
        return resultado;
    }

    // llena las cartas de desempate con las cartas sueltas, de mayor a menor
    private static void llenarKickers(int[] cuenta, int[] destino, int inicio) {
        int posicion = inicio;
        for (int valor = Carta.AS; valor >= 2 && posicion < destino.length; valor--) {
            if (cuenta[valor] == 1) {
                destino[posicion] = valor;
                posicion++;
            }
        }
    }

    @Override
    public String toString() {
        return nombre + " (" + cartas + ")";
    }
}
