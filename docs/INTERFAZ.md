# Documentación de la interfaz gráfica

## 1. Descripción general

La interfaz está hecha con Swing usando el estilo más directo: paneles (`JPanel`), etiquetas (`JLabel`), botones (`JButton`), layouts e `ImageIcon`. La ventana mide **1280x720**, no se redimensiona y todas las imágenes PNG ya vienen a su tamaño final, por lo que no se escalan en Java.

Características:

- De 2 a 6 jugadores humanos en el mismo computador.
- Solo se ve la mano del jugador activo; en el showdown se revelan las manos que siguen.
- Las 56 imágenes están en `poker/imagenes/`.
- No hay historial de partidas ni escritura en la base de datos.

## 2. Estructura

```text
poker/interfaz/
├── Main.java
├── VentanaPoker.java
├── PanelMenu.java
├── PanelMesa.java
└── GestorImagenes.java
```

La lógica vive en `poker/logica` y la lectura del catálogo de cartas en `poker/datos`. La interfaz no modifica directamente listas, manos ni fichas: solo llama a los métodos públicos de `MotorPartida` y muestra su estado.

## 3. Clases

### 3.1 Main

Punto de entrada. Crea `VentanaPoker` dentro del hilo de eventos de Swing con `SwingUtilities.invokeLater`.

### 3.2 VentanaPoker

- Hereda de `JFrame`.
- Crea una sola vez `BaseDatos` y `GestorImagenes` (la base solo se usa para cargar las imágenes).
- Usa un `CardLayout` para cambiar entre `PanelMenu` y `PanelMesa`.
- Fija el contenido en 1280x720, llama a `pack()` y desactiva el redimensionado.
- Inicia una partida con `iniciarJuego(nombres, dineros)`.
- `volverAlMenu()` solo muestra el menú.

### 3.3 PanelMenu

Hereda de `JPanel` y usa un `JLabel` con la imagen `mesa.png` como fondo. Encima coloca un panel transparente con:

- Título y subtítulo.
- `JSpinner` para elegir de 2 a 6 jugadores.
- Formulario en `GridLayout` con nombre y fichas por jugador.
- Botones `Jugar` y `Salir`.

Al cambiar el spinner se reconstruye el formulario conservando lo escrito. Validaciones:

- El nombre no puede estar vacío y los nombres deben ser diferentes.
- Las fichas deben ser un número entero, mínimo 10 y múltiplo de 5.

### 3.4 PanelMesa

Hereda de `JPanel` y usa un `JLabel` con `mesa.png` como fondo. Todo lo demás son componentes normales:

- Barra superior con botón `Menu` y etiqueta de estado (fase, turno y faltante).
- Zona central con paneles transparentes:
  - `panelArriba` y `panelAbajo` con las cajas de los jugadores.
  - `panelCartas` con cinco `JLabel`: las cartas comunitarias o casillas vacías.
  - `panelPozo` con la ficha y el texto del pozo y la apuesta.
  - `panelResumen` con una etiqueta por cada línea del resumen de botes.
- Barra inferior con los botones `Igualar`, `Subir`, `All in`, `Retirarse` y `Siguiente mano`.

Cada caja de jugador es un `JPanel` pequeño con `BoxLayout` vertical que contiene:

- Una fila con las dos cartas como `JLabel` con `ImageIcon` (reverso si están ocultas), más el icono del dealer si le corresponde.
- El nombre, el dinero y la apuesta.
- En el showdown, el nombre de su jugada.

La caja del jugador activo lleva borde dorado. Los jugadores se reparten en dos filas: los primeros `(n+1)/2` abajo y el resto arriba.

Los botones de acción se ocultan cuando la mano termina y se muestra `Siguiente mano`. Las validaciones de subida las hace `MotorPartida`; el panel solo muestra el mensaje.

| Botón | Acción |
|---|---|
| `Igualar` | Iguala o pasa; si no le alcanza queda all in. |
| `Subir` | Pide el total de la apuesta y llama a `subir()`. |
| `All in` | Apuesta todas las fichas del jugador actual. |
| `Retirarse` | Retira al jugador actual. |
| `Siguiente mano` | Prepara otra mano o vuelve al menú si la partida terminó. |
| `Menu` | Pide confirmación y vuelve al menú. |

### 3.5 GestorImagenes

Carga las imágenes una sola vez como `ImageIcon`:

- Lee la tabla `cartas` con `BaseDatos.getCartas()` y llena `ImageIcon[64]` usando el código como índice.
- Carga `mesa.png`, `reverso.png`, `ficha.png` y `dealer.png` con rutas fijas dentro de `poker/imagenes/`.

No usa `ImageIO` ni redimensiona: los PNG ya tienen el tamaño de la interfaz. La explicación de la codificación está en [DOCUMENTACION.md](DOCUMENTACION.md) y la base en [BASE_DE_DATOS.md](BASE_DE_DATOS.md).

## 4. Comunicación con la lógica

- El menú crea `MotorPartida` con `configurarPartida()` y entrega nombres y fichas.
- `PanelMesa` llama a `iniciarMano()`.
- Cada botón llama a `igualar()`, `subir()`, `allIn()` o `retirarse()`.
- Cuando la cola de turnos queda vacía, el panel llama a `avanzarFase()`.
- Si todos están all in, el ciclo avanza solo hasta el showdown.
- Al terminar la mano, el panel muestra `getResumenBotes()` y habilita `Siguiente mano`.
- Cuando queda un jugador, muestra el mensaje de fin y vuelve al menú.

La lógica no conoce Swing, botones ni imágenes.

## 5. Flujo de una mano

1. Se eligen jugadores y fichas en el menú.
2. Se pulsa `Jugar` y se reparten las cartas.
3. Se muestra la mano del jugador activo.
4. El jugador elige una acción.
5. Si la ronda termina, se avanza a flop, turn o river.
6. Si queda un solo jugador, gana sin showdown.
7. En el showdown se revelan las manos y se muestra la jugada de cada uno.
8. Se reparten los botes y aparece el resumen.
9. `Siguiente mano` elimina a los jugadores sin fichas y continúa; si queda uno, la partida termina.

## 6. Avance automático de fases

Cuando `isRondaTerminada()` es verdadero, `PanelMesa` ejecuta un ciclo simple:

```java
while (motor.isRondaTerminada()) {
    motor.avanzarFase();
}
```

Cada `avanzarFase()` reparte cartas y arma la siguiente ronda; si todos están all in, la cola queda vacía y el ciclo reparte flop, turn y river seguidos hasta el showdown. No hay `Timer`, hilos ni `Thread.sleep()`.

## 7. Imágenes

Todas las imágenes están en `poker/imagenes/` a su tamaño final:

| Archivo | Tamaño | Uso |
|---|---:|---|
| `mesa.png` | 1280x720 | Fondo del menú y de la mesa |
| `reverso.png` | 90x126 | Cartas tapadas |
| `ficha.png` | 40x40 | Icono del pozo |
| `dealer.png` | 40x40 | Botón del repartidor |
| `001000.png` … `111011.png` | 90x126 | Las 52 cartas |

El nombre de cada carta es su código binario de 6 bits más `.png`:

```text
 v v v v p p .png
 └ valor ┘ └ palo
```

- 4 bits de valor: del 2 (`0010`) a la K (`1101`) y el As (`1110`).
- 2 bits de palo: `00` diamantes, `01` corazones, `10` picas, `11` tréboles.

| Carta | Diamantes `00` | Corazones `01` | Picas `10` | Tréboles `11` |
|---|---|---|---|---|
| 2 | `001000.png` | `001001.png` | `001010.png` | `001011.png` |
| 3 | `001100.png` | `001101.png` | `001110.png` | `001111.png` |
| 4 | `010000.png` | `010001.png` | `010010.png` | `010011.png` |
| 5 | `010100.png` | `010101.png` | `010110.png` | `010111.png` |
| 6 | `011000.png` | `011001.png` | `011010.png` | `011011.png` |
| 7 | `011100.png` | `011101.png` | `011110.png` | `011111.png` |
| 8 | `100000.png` | `100001.png` | `100010.png` | `100011.png` |
| 9 | `100100.png` | `100101.png` | `100110.png` | `100111.png` |
| 10 | `101000.png` | `101001.png` | `101010.png` | `101011.png` |
| J | `101100.png` | `101101.png` | `101110.png` | `101111.png` |
| Q | `110000.png` | `110001.png` | `110010.png` | `110011.png` |
| K | `110100.png` | `110101.png` | `110110.png` | `110111.png` |
| As | `111000.png` | `111001.png` | `111010.png` | `111011.png` |

Total: 52 cartas + reverso + mesa + ficha + dealer = 56 imágenes.

## 8. Compilación y ejecución

```bash
./compilar.sh
./ejecutar.sh
```

Manualmente:

```bash
mkdir -p out
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java
java -cp "out:lib/*" interfaz.Main
```

Debe ejecutarse desde la raíz del proyecto para encontrar `poker/imagenes/` y `poker.db`.

## 9. Pruebas realizadas

- Compilación con `javac -Xlint:all` sin advertencias.
- Partidas de 2, 3, 4 y 6 jugadores.
- Igualar, subir, all in y retirarse.
- Todos all in: la mesa avanza sola hasta el showdown.
- Resumen con bote principal y botes paralelos.
- Las 52 cartas se cargan desde la tabla `cartas` de `poker.db`.
- Menú con validación de nombres, fichas y múltiplos de 5.
- Ventana fija de 1280x720.

## 10. Limitaciones

- Todos juegan en el mismo computador; no hay IA ni red.
- La ventana no se redimensiona.
- No se guarda historial de partidas.
- No se quema carta antes del flop, turn o river.
- La configuración de ciegas es fija: 5 y 10.
