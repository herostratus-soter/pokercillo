# Documentación del proyecto: Póker Destilado

## 1. Información general

Este proyecto implementa un juego de póker Texas Hold'em para 2 a 6 jugadores humanos en un solo computador. Está escrito en Java con una sola librería externa (el driver JDBC de SQLite, incluida en `lib/`) y está pensado como trabajo académico de Programación Orientada a Objetos.

El objetivo principal es demostrar, con código sencillo, los siguientes conceptos:

- Encapsulamiento.
- Métodos constructores y sobrecarga de constructores.
- Herencia, clases abstractas, polimorfismo y `@Override`.
- Uso de colas (`Queue`) para la baraja y para los turnos.
- Representación de datos con bits: cada carta es un número de 6 bits.
- Separación entre la lógica del juego y la interfaz gráfica.
- Arreglos y listas simples, sin diccionarios ni estructuras innecesarias.
- Persistencia con una base de datos SQLite real (SQL y JDBC) que complementa al juego sin de ella depender.

### Archivos del proyecto

```text
proyecto_cartas/
├── poker/                    todo el juego
│   ├── logica/               reglas del juego, sin interfaz
│   │   ├── Carta.java
│   │   ├── Baraja.java
│   │   ├── Mano.java
│   │   ├── ManoJugador.java
│   │   ├── ManoMesa.java
│   │   ├── Jugador.java
│   │   ├── Jugada.java
│   │   └── MotorPartida.java
│   ├── interfaz/             ventana, menú, mesa e imágenes
│   │   ├── Main.java
│   │   ├── VentanaPoker.java
│   │   ├── PanelMenu.java
│   │   ├── PanelMesa.java
│   │   └── GestorImagenes.java
│   ├── datos/                acceso a la base de datos SQLite
│   │   ├── BaseDatos.java
│   │   ├── RegistroCarta.java
│   │   └── RegistroVictoria.java
│   └── imagenes/             PNG de las cartas y de la mesa
├── lib/                      driver JDBC de SQLite (sqlite-jdbc.jar)
├── datos/                    poker.db, se crea solo al ejecutar (no va al repositorio)
├── docs/                     documentación (fuera de poker/)
│   ├── DOCUMENTACION.md
│   ├── INTERFAZ.md
│   └── BASE_DE_DATOS.md
├── compilar.sh
├── ejecutar.sh
└── README.md
```

La carpeta `out/` aparece al compilar y se puede borrar sin problema.

La documentación detallada de la interfaz está en [INTERFAZ.md](INTERFAZ.md).

---

## 2. Codificación binaria de las cartas

Cada carta se guarda en **un solo número entero de 6 bits**. No hay atributos separados para el número, el palo o el color: todo sale de ese número.

```text
   bit 5  bit 4  bit 3  bit 2     bit 1  bit 0
 +------+------+------+------+  +------+------+
 |          valor (4 bits)   |  | palo (2 bits)|
 +------+------+------+------+  +------+------+
   más significativos (MSB)       menos significativos (LSB)
```

### 2.1 Valor: los 4 bits de la izquierda

| Carta | Valor | Bits |
|---|---:|---|
| 2 | 2 | `0010` |
| 3 | 3 | `0011` |
| 4 | 4 | `0100` |
| 5 | 5 | `0101` |
| 6 | 6 | `0110` |
| 7 | 7 | `0111` |
| 8 | 8 | `1000` |
| 9 | 9 | `1001` |
| 10 | 10 | `1010` |
| J | 11 | `1011` |
| Q | 12 | `1100` |
| K | 13 | `1101` |
| As | 14 | `1110` |

El As vale 14, así que es la carta más alta sin necesidad de conversiones. Los valores `0000`, `0001` y `1111` no se usan.

### 2.2 Palo: los 2 bits de la derecha

| Bits | Palo | Color |
|---|---|---|
| `00` | diamantes | rojo |
| `01` | corazones | rojo |
| `10` | picas | negro |
| `11` | tréboles | negro |

**Los palos no tienen jerarquía.** Ningún palo le gana a otro y nunca se usan para desempatar ni para decidir qué carta es más alta. Los dos bits solo sirven para:

- identificar el palo (saber si cinco cartas forman color o escalera de color),
- saber el color con que se dibuja la carta (`00` y `01` son rojos),
- formar el nombre del archivo de la imagen.

### 2.3 Operaciones con bits

| Qué se quiere | Operación | Ejemplo con `111011` |
|---|---|---|
| Armar la carta | `(valor << 2) \| palo` | `(14 << 2) \| 3` = `111000 \| 11` = `111011` |
| Obtener el valor | `carta >> 2` | `111011 >> 2` = `1110` = 14 (As) |
| Obtener el palo | `carta & 0b11` | `111011 & 000011` = `11` = tréboles |

- `<< 2` corre los bits dos lugares a la izquierda y deja libres los dos de la derecha para el palo.
- `|` junta el valor y el palo en un mismo número.
- `>> 2` corre los bits dos lugares a la derecha: el palo se pierde y queda solo el valor.
- `& 0b11` es una máscara: deja pasar solo los dos bits de la derecha.

**Para saber qué carta es mayor se compara solo el valor**, es decir `carta >> 2`. Por ejemplo, la K de tréboles (`110111`) y la K de diamantes (`110100`) valen lo mismo: las dos dan `1101` al correr los bits.

Más ejemplos:

| Carta | Valor | Palo | Código | Decimal |
|---|---|---|---|---:|
| 2 de diamantes | `0010` | `00` | `001000` | 8 |
| 7 de corazones | `0111` | `01` | `011101` | 29 |
| 10 de picas | `1010` | `10` | `101010` | 42 |
| K de corazones | `1101` | `01` | `110101` | 53 |
| As de tréboles | `1110` | `11` | `111011` | 59 |

### 2.4 Nombre de las imágenes

Cada carta tiene una imagen PNG cuyo nombre es su código binario escrito como texto, siempre con 6 dígitos:

```text
poker/imagenes/001000.png    2 de diamantes
poker/imagenes/110101.png    K de corazones
poker/imagenes/111011.png    As de tréboles
```

Así la interfaz carga las 52 imágenes con dos ciclos, sin listas de nombres:

```java
for (int valor = 2; valor <= Carta.AS; valor++) {
    for (int palo = 0; palo < 4; palo++) {
        Carta carta = new Carta(valor, palo);
        cartas[carta.getCodigo()] = cargar(carta.getNombreArchivo());
    }
}
```

El código de la carta también sirve como índice del arreglo de imágenes (`Image[64]`, porque con 6 bits hay 64 números posibles).

---

## 3. Reglas implementadas

### 3.1 Baraja

- 52 cartas: 13 valores (2 al As) por 4 palos.
- Se mezcla al comenzar cada mano.
- La baraja es una **cola**: las cartas se reparten desde el frente.

### 3.2 Jugadores

- Entre 2 y 6 jugadores.
- Cada jugador empieza con las fichas que se escriban en el menú: mínimo 10 y múltiplo de 5.
- Cada jugador recibe 2 cartas privadas por mano.
- Solo se muestran las cartas del jugador que tiene el turno. En el showdown se revelan las manos de los que siguen en juego.
- Un jugador queda eliminado cuando termina una mano con 0 fichas.

### 3.3 Mano

1. Se cobran las ciegas.
2. Se reparten 2 cartas privadas a cada jugador.
3. Ronda de apuestas preflop.
4. Flop (3 cartas comunitarias) y ronda de apuestas.
5. Turn (1 carta) y ronda de apuestas.
6. River (1 carta) y ronda de apuestas.
7. Showdown: gana la mejor combinación de 5 cartas entre las 7 disponibles.
8. Se reparten el bote principal y los botes paralelos.
9. Se eliminan los jugadores sin fichas.

La partida continúa hasta que quede un solo jugador.

### 3.4 Ciegas y repartidor

- Ciega pequeña: 5 fichas. Ciega grande: 10 fichas.
- El repartidor rota al finalizar cada mano.
- Con 3 o más jugadores, la ciega pequeña la pone el siguiente al repartidor y la grande el siguiente a la pequeña.
- Con 2 jugadores, el repartidor pone la ciega pequeña y el otro la grande.
- Preflop empieza el siguiente a la ciega grande. En flop, turn y river empieza el siguiente al repartidor.
- Si a un jugador no le alcanza para su ciega, pone lo que tiene y queda all-in.

### 3.5 Acciones de apuestas

| Acción | Qué hace |
|---|---|
| Igualar | Pone lo que falta para igualar la apuesta. Si no falta nada, pasa. Si no le alcanza, pone todo lo que tiene y queda all-in. |
| Subir | Sube la apuesta de la ronda. Mínimo: apuesta actual más la ciega grande. Máximo: todas sus fichas. Debe ser múltiplo de 5. |
| All in | Apuesta todas sus fichas. |
| Retirarse | Abandona la mano y pierde lo apostado. |

Un all-in puede quedar por debajo de la subida mínima y no ser múltiplo de 5, porque el jugador pone exactamente lo que tiene.

### 3.6 All-in, bote principal y botes paralelos

Un jugador all-in sigue en la mano hasta el showdown, pero **solo puede ganar de cada rival lo mismo que él apostó**. Lo que los demás apuestan por encima de eso va a un bote paralelo (side pot) que él no puede ganar.

Con esto, un jugador con muchas fichas ya no gana solo por subir más de lo que los demás pueden igualar: quien no alcanza va all-in, sigue jugando por la parte que sí cubrió, y el resto vuelve a quien lo apostó.

Ejemplo con dos jugadores:

- Ana tiene 500 fichas y Beto tiene 100.
- Ana va all-in con 500. Beto iguala con sus 100.
- **Bote principal: 200** (100 de cada uno). Lo gana la mejor mano.
- **Bote paralelo: 400**. Solo Ana puso fichas ahí, así que vuelven a Ana.
- Si gana Beto termina con 200 y Ana con 400. Si gana Ana, se lleva todo.

Ejemplo con tres jugadores, todos all-in con 50, 200 y 500 fichas:

| Bote | Fichas | Quién puede ganarlo |
|---|---:|---|
| Principal | 50 × 3 = 150 | los tres |
| Paralelo 1 | 150 × 2 = 300 | el de 200 y el de 500 |
| Paralelo 2 | 300 | solo el de 500 (se le devuelve) |

Cuando todos los jugadores que quedan están all-in (o solo uno tiene fichas), ya no hay apuestas: el juego reparte solo las cartas que faltan y llega al showdown.

### 3.7 Simplificaciones

- No se quema una carta antes del flop, turn o river.
- Un all-in por debajo de la subida mínima reabre la ronda igual que una subida normal.
- Si un bote no se puede dividir exacto entre los que empatan, la ficha sobrante va al primero de la lista.
- La privacidad de las cartas es limitada porque todos comparten la misma pantalla.

---

## 4. Arquitectura general

### 4.1 Diagrama de clases

```text
                            +------------------+
                            |      Carta       |
                            +------------------+
                            | - codigo (6 bits)|
                            +------------------+
                            | + getValor()     |
                            | + getPalo()      |
                            +------------------+
                              ^          ^
                    contiene  |          |  contiene
                              |          |
+------------------+   +------+----------+------+     +----------------+
|     Baraja       |   |          Mano          |     |    Jugada      |
+------------------+   +------------------------+     +----------------+
| - cartas: Queue  |   | # cartas: List<Carta>  |     | - tipo         |
+------------------+   | + recibirCarta()       |     | - nombre       |
| + tomarCarta()   |   | + getCartas()          |     | - cartas       |
+------------------+   | + limpiar()            |     | - desempate    |
                       | + getMaximoCartas()    |     +----------------+
                       | + getEtiqueta()        |     | + comparar()   |
                       +------------------------+     +----------------+
                              ^          ^
                +-------------+          +-------------+
                |                                      |
       +------------------+                  +------------------+
       |   ManoJugador    |                  |     ManoMesa     |
       +------------------+                  +------------------+
       | maximo: 2        |                  | maximo: 5        |
       +------------------+                  +------------------+
                ^
                | tiene
       +------------------+
       |     Jugador      |
       +------------------+
       | - nombre         |
       | - mano           |
       | - dinero         |
       | - apuestaRonda   |
       | - apuestaMano    |
       | - retirado       |
       +------------------+
                ^
                | muchos
       +--------------------+
       |    MotorPartida    |
       +--------------------+
       | - jugadores        |
       | - mesa             |
       | - baraja           |
       | - turnos: Queue    |
       | - pozo             |
       | - apuestaActual    |
       | - indiceRepartidor |
       | - fase             |
       | - resumenBotes     |
       +--------------------+
```

### 4.2 Responsabilidades

| Clase | Responsabilidad |
|---|---|
| `Carta` | Guardar una carta en 6 bits y saber su valor, palo, nombre y archivo de imagen. |
| `Baraja` | Construir las 52 cartas, mezclarlas y repartirlas desde una cola. |
| `Mano` | Clase abstracta que guarda cartas y define lo común de una mano. |
| `ManoJugador` | Mano privada de 2 cartas. |
| `ManoMesa` | Cartas comunitarias, hasta 5. |
| `Jugador` | Guardar nombre, mano, fichas, apuestas y estado (retirado, all-in). |
| `Jugada` | Evaluar las combinaciones de póker y comparar dos jugadas. |
| `MotorPartida` | Dirigir la partida: ciegas, cola de turnos, apuestas, fases, showdown y botes. |
| `BaseDatos` (paquete `datos`) | Crear la base SQLite, sembrar el catálogo de cartas, guardar resultados y responder por el histórico. La lógica del juego no la conoce. |

No se crearon clases como `Mesa`, `Pozo`, `Bote` o `Evaluador` porque no aportarían comportamiento propio: la mesa es una `ManoMesa`, el pozo es un entero, los botes se calculan y se pagan en el mismo ciclo, y la evaluación vive en `Jugada`.

---

## 5. Explicación de las clases

### 5.1 Carta

Tiene un solo atributo privado:

```java
private int codigo;
```

El constructor arma el código con el valor (2 a 14) y el palo (0 a 3):

```java
public Carta(int valor, int palo) {
    this.codigo = (valor << 2) | palo;
}
```

Métodos:

| Método | Qué retorna |
|---|---|
| `getCodigo()` | El número de 6 bits. |
| `getValor()` | `codigo >> 2`. |
| `getPalo()` | `codigo & 0b11`. |
| `getNombre()` | `2` a `10`, `J`, `Q`, `K` o `As`. |
| `getNombreArchivo()` | Los 6 bits como texto más `.png`, por ejemplo `111011.png`. |
| `toString()` | Por ejemplo `As de treboles`. |

Las constantes `Carta.J`, `Carta.Q`, `Carta.K` y `Carta.AS` (11, 12, 13 y 14) evitan números sueltos en el código.

La clase no tiene setters: una carta no cambia después de creada.

### 5.2 Baraja

```java
private Queue<Carta> cartas = new LinkedList<>();
```

El constructor genera las 52 cartas con dos ciclos (valores 2 a 14 y palos 0 a 3), las mezcla con `Collections.shuffle()` en una lista temporal y las pasa a la cola con `offer()`.

`tomarCarta()` saca la carta del frente:

```java
public Carta tomarCarta() {
    return cartas.poll();
}
```

`poll()` retorna `null` si la cola está vacía, así que no hace falta revisar antes.

### 5.3 Mano

`Mano` es una **clase abstracta**: no se crea con `new Mano()` porque siempre es la mano de un jugador o la de la mesa.

```java
protected List<Carta> cartas = new ArrayList<>();

public abstract int getMaximoCartas();
public abstract String getEtiqueta();
```

`recibirCarta()` usa el máximo que define cada subclase:

```java
public void recibirCarta(Carta carta) {
    if (carta != null && cartas.size() < getMaximoCartas()) {
        cartas.add(carta);
    }
}
```

`Mano` no sabe si el máximo es 2 o 5: cada subclase responde con su valor. `getCartas()` retorna una copia para que nadie modifique la lista interna.

### 5.4 ManoJugador y ManoMesa

Las dos heredan de `Mano` e implementan los métodos abstractos con `@Override`:

| Clase | Máximo | Etiqueta | Extra |
|---|---:|---|---|
| `ManoJugador` | 2 | `mano privada` | `getCartaUno()` y `getCartaDos()` para dibujar cada carta. |
| `ManoMesa` | 5 | `mesa` | Ninguno. |

### 5.5 Jugador

```java
private String nombre;
private ManoJugador mano;
private int dinero;
private int apuestaRonda;
private int apuestaMano;
private boolean retirado;
```

- `apuestaRonda`: fichas puestas en la ronda actual. Se reinicia en cada ronda.
- `apuestaMano`: fichas puestas en toda la mano. Con este total se arman los botes.

Tiene dos constructores (sobrecarga): `Jugador(String)` llama a `Jugador(String, int)` con `this(nombre, 0)`.

Métodos importantes:

- `pagar(int monto)`: valida, resta las fichas y las suma a `apuestaRonda` y `apuestaMano`.
- `estaAllIn()`: `true` si no se retiró y tiene 0 fichas.
- `retirarse()`, `recibirPozo(int)`, `prepararNuevaMano()`, `reiniciarApuestaRonda()`.

El dinero nunca se modifica desde fuera: solo con `pagar()` y `recibirPozo()`.

### 5.6 Jugada

Evalúa las manos de póker. Las categorías son constantes de menor a mayor:

```java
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
```

`mejorJugada()` recibe las 7 cartas, forma las 21 combinaciones de 5 con cinco ciclos anidados y se queda con la mejor.

`evaluarCinco()` analiza 5 cartas:

1. Toma el valor de cada carta con `getValor()` (los 4 bits altos) y cuenta cuántas veces aparece cada uno en un arreglo.
2. Revisa si los cinco palos son iguales comparando `getPalo()`. Es una comparación de igualdad, no de jerarquía.
3. Revisa si los valores forman escalera. El As vale 14, y en la escalera baja `A-2-3-4-5` cuenta como 1.
4. Cuenta cuartetos, tríos y parejas.
5. Decide la categoría y arma el arreglo de desempate.

| Categoría | Desempate |
|---|---|
| Carta alta | Las 5 cartas de mayor a menor |
| Pareja | Valor de la pareja y las 3 cartas restantes |
| Doble pareja | Pareja alta, pareja baja y kicker |
| Trío | Valor del trío y 2 kickers |
| Escalera | Valor más alto de la escalera |
| Color | Las 5 cartas de mayor a menor |
| Full | Valor del trío y valor de la pareja |
| Póker | Valor del cuarteto y kicker |
| Escalera de color | Valor más alto de la escalera |
| Escalera real | 14 |

`comparar()` compara primero la categoría y luego el desempate posición por posición. Retorna `1`, `-1` o `0`. En el desempate solo hay valores, nunca palos: dos manos iguales en valores empatan.

### 5.7 MotorPartida

Es la clase más grande porque dirige todo el juego. No usa consola ni Swing: la interfaz llama a sus métodos públicos y lee su estado con getters.

Atributos principales:

```java
private List<Jugador> jugadores = new ArrayList<>();
private ManoMesa mesa = new ManoMesa();
private Baraja baraja;
private Queue<Jugador> turnos = new LinkedList<>();
private List<String> resumenBotes = new ArrayList<>();

private int pozo;
private int apuestaActual;
private int indiceRepartidor;
private String fase;
```

Métodos públicos:

| Método | Función |
|---|---|
| `configurarPartida()` | Crea los jugadores con sus nombres y fichas. |
| `iniciarMano()` | Limpia el estado, cobra ciegas y reparte las cartas privadas. |
| `igualar()` | Iguala, pasa o va all-in si no alcanza. |
| `subir(int)` | Sube la apuesta validando el rango y los múltiplos de 5. |
| `allIn()` | Apuesta todas las fichas del jugador actual. |
| `retirarse()` | Retira al jugador actual. |
| `avanzarFase()` | Pasa a flop, turn, river o showdown. |
| `siguienteMano()` | Rota el repartidor, elimina jugadores sin fichas y empieza otra mano. |
| `getJugadorActual()` | Jugador al frente de la cola de turnos. |
| `getFaltante()`, `getMinimoSubida()`, `getMaximoSubida()` | Datos para los botones. |
| `getJugadaDe(Jugador)` | Jugada de un jugador en el showdown. |
| `getResumenBotes()` | Una línea de texto por cada bote repartido. |
| `isRondaTerminada()`, `isManoTerminada()`, `isPartidaTerminada()` | Estado del juego. |

Métodos privados importantes:

| Método | Función |
|---|---|
| `llenarTurnos()` | Llena la cola en orden circular con los jugadores que pueden apostar. |
| `cerrarRondaSiNadieApuesta()` | Vacía la cola si solo queda un jugador con fichas y no debe nada. |
| `cobrar()` | Pasa fichas del jugador al pozo; si no le alcanza, cobra lo que tiene. |
| `showdown()` | Evalúa las jugadas de los que siguen en la mano. |
| `repartirBotes()` | Arma y paga el bote principal y los paralelos. |
| `buscarGanadores()` | Busca la mejor jugada entre los candidatos de un bote. |
| `ganarSinShowdown()` | Entrega el pozo cuando todos los demás se retiran. |

---

## 6. Base de datos

El juego guarda datos persistentes en **SQLite**: una base de datos de un solo archivo (`datos/poker.db`) a la que se accede desde Java con **JDBC**, usando el driver `sqlite-jdbc` que viene en `lib/`. Los detalles completos están en [BASE_DE_DATOS.md](BASE_DE_DATOS.md); aquí va el resumen.

### 6.1 Las dos tablas

| Tabla | Contenido | Filas |
|---|---:|
| `cartas` | Código de 6 bits (clave primaria), nombre y archivo | 52 |
| `resultados` | Fecha, ganador y fichas finales de cada partida terminada | crece al jugar |

### 6.2 Cómo se relaciona con el resto del proyecto

- La **lógica** (`logica/`) no conoce la base de datos: la codificación de 6 bits de `Carta` sigue siendo la fuente de verdad y la tabla `cartas` la cataloga con el mismo código.
- **`GestorImagenes`** lee de la base el archivo de cada carta y la ruta de cada recurso.
- **`PanelMesa`** guarda una fila en `resultados` cuando termina una partida (`INSERT`).
- **`PanelMenu`** muestra el histórico de victorias con un `GROUP BY` (`SELECT`).

### 6.3 Creación automática

La primera vez que se ejecuta, `BaseDatos` crea la carpeta `datos/`, las dos tablas con `CREATE TABLE IF NOT EXISTS` y siembra los datos iniciales con `INSERT OR IGNORE` (al reabrir el juego, las cartas no se duplican). El archivo de la base no se sube al repositorio (está en `.gitignore`); el driver sí.

### 6.4 Por qué SQLite

Es el motor de base de datos más difundido del mundo, es embebida (no necesita servidor), usa SQL real y en Java el camino estándar es JDBC con `sqlite-jdbc`. El único costo es una librería externa, que viene incluida en `lib/` para que el proyecto compile sin descargar nada.

---

## 7. Conceptos de programación orientada a objetos

### 7.1 Encapsulamiento

- `Carta` tiene su código privado y sin setters.
- `Jugador` solo cambia su dinero con `pagar()` y `recibirPozo()`.
- `Baraja` tiene su cola privada y solo entrega cartas con `tomarCarta()`.
- `Mano.getCartas()` retorna una copia.
- En `MotorPartida` el pozo y la cola de turnos son privados.

`Mano` usa `protected` en su lista porque `ManoJugador` la necesita para `getCartaUno()` y `getCartaDos()`.

### 7.2 Constructores y sobrecarga

- `Carta(int, int)` arma el código binario.
- `Baraja()` construye y mezcla.
- `Jugador(String)` y `Jugador(String, int)`: el primero reutiliza al segundo con `this(nombre, 0)`.
- `Jugada(...)` es privado: solo se crea desde `mejorJugada()`.

### 7.3 Herencia, abstracción y polimorfismo

```text
Mano (abstracta)
├── ManoJugador
└── ManoMesa
```

`Mano` contiene lo común (la lista, `recibirCarta()`, `limpiar()`, `toString()`) y las subclases solo definen lo que cambia.

```java
Mano mano = jugador.getMano();
mano.recibirCarta(carta);
```

Aunque la variable es de tipo `Mano`, se ejecuta el `getMaximoCartas()` de la subclase real: la mano del jugador acepta 2 cartas y la mesa 5.

También hay polimorfismo al declarar las colecciones por su tipo general:

```java
private Queue<Jugador> turnos = new LinkedList<>();
private List<Jugador> jugadores = new ArrayList<>();
```

Hay que distinguir herencia (`ManoJugador` **es una** `Mano`) de composición (`Jugador` **tiene una** `ManoJugador`).

### 7.4 `@Override`

Se usa en `getMaximoCartas()`, `getEtiqueta()` y en los `toString()`. Ayuda a detectar errores de escritura y deja claro que el método viene de la superclase.

### 7.5 Interfaces

No se crearon interfaces propias porque ninguna clase las necesita. Solo se usan las de Java: `List`, `Queue` y `ActionListener` para los botones.

### 7.6 Colas (`Queue`)

Una cola es una estructura FIFO: el primero que entra es el primero que sale. El proyecto la usa en dos lugares donde encaja de forma natural.

**Baraja.** Las cartas se reparten una por una desde arriba del mazo y nunca se devuelven durante la mano:

```java
private Queue<Carta> cartas = new LinkedList<>();
cartas.offer(carta);     // al construir
cartas.poll();           // al repartir
```

**Turnos.** Los jugadores actúan en orden y cada uno espera a que termine el anterior:

```java
private Queue<Jugador> turnos = new LinkedList<>();
```

| Operación | Uso |
|---|---|
| `offer(jugador)` | Agrega un jugador al final de la cola. |
| `peek()` | Consulta quién tiene el turno, sin sacarlo. |
| `poll()` | Saca al jugador que ya actuó. |
| `isEmpty()` | Indica si la ronda terminó. |
| `clear()` | Vacía la cola. |

Funcionamiento de una ronda:

1. `llenarTurnos()` pone en la cola, en orden circular, a los jugadores que no se retiraron y que todavía tienen fichas. Los que están all-in no entran porque ya no pueden apostar.
2. El jugador del frente (`peek()`) es el que actúa.
3. Si iguala, pasa o se retira, sale de la cola con `poll()`.
4. Si sube, la cola se vuelve a llenar con todos los demás jugadores con fichas, empezando por el siguiente, para que respondan a la subida.
5. La ronda termina cuando la cola queda vacía.

No se usan colas donde no aportan: la lista de jugadores necesita índices para ubicar los asientos y el repartidor, las manos se leen por posición y los botes se pagan en el mismo ciclo en que se calculan.

### 7.7 Relaciones entre clases

- `Jugador` tiene una `ManoJugador`: composición.
- `MotorPartida` tiene una `ManoMesa` y una `Baraja`: composición.
- `MotorPartida` tiene muchos `Jugador`: agregación.
- `Mano` y `Baraja` tienen muchas `Carta`: composición.
- `MotorPartida` usa `Jugada` en el showdown.

Cada clase tiene una sola responsabilidad (alta cohesión) y se comunica con las demás solo por métodos públicos (bajo acoplamiento).

---

## 8. Algoritmos

### 8.1 Construcción de la baraja

```text
para valor desde 2 hasta 14:
    para palo desde 0 hasta 3:
        crear carta con codigo = (valor << 2) | palo
mezclar
pasar las cartas a la cola
```

Resultado: 13 × 4 = 52 cartas, todas con un código distinto.

### 8.2 Ronda de apuestas con cola

```text
llenar la cola con los jugadores que pueden apostar
mientras la cola no este vacia:
    jugador = frente de la cola
    si iguala o pasa:
        paga lo que falta (o todo lo que tiene) y sale de la cola
    si se retira:
        sale de la cola
    si sube o va all in:
        paga y se actualiza la apuesta actual
        la cola se llena otra vez con los demas jugadores con fichas
    si solo queda un jugador en la mano: gana sin showdown
    si solo un jugador tiene fichas y no debe nada: se vacia la cola
```

Ejemplo con tres jugadores A, B y C (repartidor A):

- Ciegas: B = 5, C = 10. Cola inicial: A, B, C.
- A iguala 10. Cola: B, C.
- B sube a 20. La cola se llena con los demás: C, A.
- C iguala 10 más. A iguala 10 más.
- La cola queda vacía y termina la ronda.

### 8.3 Evaluación de jugadas

De las 7 cartas disponibles se forman las C(7,5) = 21 combinaciones de 5, se evalúa cada una con `evaluarCinco()` y se conserva la mejor.

Si dos jugadas tienen la misma categoría se compara el desempate:

- Dos parejas iguales: gana el kicker más alto.
- Dos colores: gana la carta más alta; si empatan, la siguiente.
- Dos escaleras: gana la que termina más alto.
- Dos full: gana el trío más alto; si empatan, la pareja.

Todas las comparaciones usan el valor de la carta (`carta >> 2`). El palo nunca desempata.

### 8.4 Bote principal y botes paralelos

En el showdown, `repartirBotes()` separa las fichas por **niveles**. Cada nivel es lo que apostó el jugador que menos puso entre los que siguen en la mano.

```text
aportes = lo que cada jugador puso en la mano (incluye a los retirados)
mientras quede algun aporte:
    nivel = menor aporte pendiente entre los jugadores no retirados
    bote = 0
    para cada jugador:
        parte = el menor entre su aporte y el nivel
        bote = bote + parte
        aporte = aporte - parte
    candidatos = jugadores no retirados que pusieron fichas en este nivel
    ganadores = los candidatos con la mejor jugada
    repartir el bote entre los ganadores
```

El primer bote es el principal y los siguientes son los paralelos. Las fichas de los jugadores retirados entran a los botes, pero ellos no pueden ganarlos.

Ejemplo: A puso 50 (all-in), B puso 200 (all-in), C puso 200 y D se retiró después de poner 20.

| Vuelta | Nivel | Aportes antes (A, B, C, D) | Bote | Candidatos |
|---|---:|---|---:|---|
| 1 | 50 | 50, 200, 200, 20 | 50 + 50 + 50 + 20 = 170 | A, B, C |
| 2 | 150 | 0, 150, 150, 0 | 150 + 150 = 300 | B, C |

Si A tiene la mejor mano gana 170, y el bote de 300 se decide entre B y C.

Cuando un nivel tiene un solo candidato, son fichas que nadie más pudo igualar y vuelven a ese jugador.

Si todos los demás se retiran no hay showdown: el único jugador que queda se lleva todo el pozo.

### 8.5 Complejidad

| Algoritmo | Costo aproximado |
|---|---|
| Construir y mezclar la baraja | 52 pasos |
| Evaluar 7 cartas | 21 combinaciones, costo constante |
| Ronda de apuestas | una vuelta por cada acción |
| Repartir botes | a lo más un bote por jugador |

El problema es pequeño y no necesita optimizaciones.

---

## 9. Flujo completo de una mano

1. El menú crea la partida con `configurarPartida()`.
2. `PanelMesa` llama a `iniciarMano()`: baraja nueva, ciegas y 2 cartas por jugador.
3. La interfaz muestra la mano del jugador que está al frente de la cola.
4. El jugador usa `igualar`, `subir`, `all in` o `retirarse`.
5. Cuando la cola queda vacía, la interfaz llama a `avanzarFase()`.
6. Se reparten flop, turn y river con una ronda de apuestas entre cada uno. Si nadie puede apostar, la interfaz avanza sola.
7. Si solo queda un jugador, gana sin showdown. Si quedan dos o más, hay showdown y se reparten los botes.
8. Con `siguiente mano` se eliminan los jugadores sin fichas y rota el repartidor.
9. Cuando queda un solo jugador, la partida termina y se vuelve al menú.

---

## 10. Compilación y ejecución

Se necesita Java 21:

```bash
sudo pacman -S --needed jdk21-openjdk
```

Desde la raíz del proyecto:

```bash
./compilar.sh
./ejecutar.sh
```

O manualmente:

```bash
mkdir -p out
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java
java -cp "out:lib/*" interfaz.Main
```

El driver de SQLite viene incluido en `lib/`, no hay que descargar nada. El juego debe ejecutarse desde la raíz del proyecto porque busca las imágenes en `poker/imagenes/` y crea la base de datos en `datos/poker.db`.

---

## 11. Casos de prueba

### 11.1 Cartas

- Las 52 cartas de la baraja tienen códigos distintos y menores a 64.
- `getValor()` coincide con `codigo >> 2` y `getPalo()` con `codigo & 0b11`.
- El As de tréboles da `111011.png` y el 2 de diamantes da `001000.png`.
- Diamantes y corazones son rojos; picas y tréboles son negros.

### 11.2 Evaluación de jugadas

| Caso | Cartas de ejemplo | Resultado esperado |
|---|---|---|
| Escalera real | As, K, Q, J, 10 del mismo palo | Escalera real |
| Escalera de color baja | As, 2, 3, 4, 5 del mismo palo | Escalera de color con alto 5 |
| Póker | 9, 9, 9, 9, As | Póker de nueves con kicker As |
| Full | K, K, K, 2, 2 | Full |
| Color | As, K, 9, 5, 2 del mismo palo | Color |
| Escalera baja | As, 2, 3, 4, 5 | Escalera con alto 5 |
| Escalera alta | 10, J, Q, K, As | Escalera con alto 14 |
| Trío | 7, 7, 7, As, 10 | Trío |
| Doble pareja | 10, 10, 6, 6, As | Doble pareja, desempate 10, 6, 14 |
| Pareja | Q, Q, As, 9, 4 | Pareja |
| Carta alta | As, K, 9, 7, 5 | Carta alta |

También: pareja de ases le gana a pareja de reyes; dos manos con los mismos valores y palos distintos empatan; entre 7 cartas se elige la mejor combinación.

### 11.3 All-in y botes

| Caso | Resultado esperado |
|---|---|
| 500 contra 100, los dos all-in | Bote principal de 200 y 400 que vuelven al de 500. |
| 50, 200 y 500, todos all-in | Tres botes: 150, 300 y 300. El de 50 gana 150 como máximo. |
| Igualar sin fichas suficientes | El jugador queda all-in y no se retira. |
| Ciegas con 3 y 7 fichas | Los dos quedan all-in con lo que tienen. |
| Dos jugadores, la ciega deja a uno sin fichas | No hay turnos: la mano corre sola hasta el showdown. |
| Subida bajo el mínimo, no múltiplo de 5 o sobre el máximo | Se rechaza con un mensaje. |
| Miles de partidas con acciones al azar | La suma de fichas de la mesa nunca cambia y siempre hay un ganador. |

### 11.4 Interfaz

- Partida de 3 jugadores todos all-in: la mesa avanza sola y muestra el resumen de los tres botes.
- Una imagen de prueba llamada `111011.png` se carga como As de tréboles.
- Compilación con `javac -Xlint:all` sin advertencias.

Las pruebas se hicieron con programas temporales fuera del proyecto. No se agregó una clase de pruebas para mantener el proyecto con pocas clases.

### 11.5 Base de datos

- La primera ejecución crea `datos/poker.db` con las dos tablas y las 52 cartas.
- `codigo = 59` retorna `As de treboles` y `111011.png`, coherente con `Carta.java`.
- Reabrir la base de datos no duplica cartas.
- `INSERT` y `GROUP BY`: las victorias registradas se consultan en el orden correcto.
- `GestorImagenes` funciona con la base disponible y también si falla (las consultas retornan listas vacías y los paneles dibujan su color base).
- El esquema se verificó con la CLI `sqlite3` (`.schema` y `SELECT`).

---

## 12. Limitaciones conocidas

- No hay inteligencia artificial ni juego en red: todos los jugadores son humanos y comparten la pantalla.
- No se quema carta antes del flop, turn o river.
- La base de datos guarda el ganador y las fichas finales de cada partida, no el detalle mano por mano.
- Las ciegas son fijas (5 y 10).
- Un all-in menor a la subida mínima reabre las apuestas.

---

## 13. Glosario

- **Bit:** dígito binario, 0 o 1.
- **MSB / LSB:** bits más significativos (izquierda) y menos significativos (derecha).
- **Máscara:** número que se usa con `&` para quedarse solo con algunos bits.
- **Ciega pequeña / grande:** apuestas obligatorias de 5 y 10 fichas.
- **Repartidor:** jugador cuya posición rota cada mano.
- **Preflop, flop, turn, river:** las cuatro rondas de apuestas.
- **Showdown:** momento en que se revelan las manos.
- **Pozo:** total de fichas apostadas en la mano.
- **All-in:** apostar todas las fichas.
- **Bote principal:** fichas que todos los jugadores de la mano alcanzaron a cubrir.
- **Bote paralelo (side pot):** fichas apostadas por encima de lo que un jugador all-in pudo cubrir.
- **Kicker:** carta de desempate.
- **Full:** trío más pareja.
- **Póker:** cuatro cartas del mismo valor.
- **Color:** cinco cartas del mismo palo.
- **Escalera:** cinco cartas consecutivas.
- **FIFO:** primero en entrar, primero en salir. Es el comportamiento de la cola.
- **SQLite:** base de datos embebida que vive en un solo archivo, sin servidor. Es el motor más difundido del mundo.
- **JDBC:** la API estándar de Java (`java.sql`) para conectar programas a bases de datos. El driver `sqlite-jdbc` es el que habla con SQLite.
- **Record:** clase inmutable de Java que solo transporta datos; se usa para las filas que retornan las consultas.
- **Clave primaria:** columna (o columnas) que identifica de forma única cada fila de una tabla.
