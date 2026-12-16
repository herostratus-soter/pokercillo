# Documentación de la interfaz gráfica

## 1. Descripción general

La interfaz gráfica está hecha con Swing, usando paneles y botones con `ActionListener`. Su función es mostrar el juego que administra `MotorPartida` y permitir que todos los jugadores jueguen en el mismo computador, sin inteligencia artificial.

Características principales:

- De 2 a 6 jugadores humanos.
- Solo se ve la mano del jugador activo.
- En el showdown se revelan las manos de los jugadores que siguen en la mano.
- La ventana mide 1280x720 y arranca maximizada; el dibujo se escala según su tamaño.
- Las 56 imágenes PNG están incluidas en `poker/imagenes/`.
- Al finalizar una partida se puede volver al menú principal.

## 2. Estructura de la interfaz

```text
poker/interfaz/
├── Main.java
├── VentanaPoker.java
├── PanelMenu.java
├── PanelMesa.java
└── GestorImagenes.java
```

La lógica está separada en `poker/logica` y el acceso a la base de datos en `poker/datos`. La interfaz no modifica directamente las listas, las manos ni las fichas: solo llama a los métodos públicos de `MotorPartida` y dibuja el estado que devuelve. De la base de datos solo consulta el catálogo de cartas y el histórico de victorias, y guarda el ganador de cada partida.

## 3. Clases de la interfaz

### 3.1 Main

Archivo: `Main.java`

Es el punto de entrada. Crea `VentanaPoker` dentro del hilo de eventos de Swing.

### 3.2 VentanaPoker

Archivo: `VentanaPoker.java`

Responsabilidades:

- Crear la ventana principal.
- Crear una sola vez el `BaseDatos` y el `GestorImagenes` que comparten los paneles.
- Cambiar entre el menú y la mesa con `CardLayout`.
- Iniciar una partida con los datos del menú.
- Refrescar el histórico de victorias al volver al menú.

### 3.3 PanelMenu

Archivo: `PanelMenu.java`

Es el menú inicial. Permite:

- Elegir la cantidad de jugadores entre 2 y 6.
- Escribir el nombre de cada jugador.
- Escribir las fichas iniciales de cada jugador.
- Iniciar la partida.
- Salir del programa.

Además muestra en una línea inferior el **histórico de victorias** guardado en la base de datos (consulta `SELECT ... GROUP BY ganador`). El método `actualizarHistorial()` se llama al crear el menú y cada vez que se vuelve a él desde la mesa.

El fondo del menú es la misma imagen `mesa.png` del tablero, estirada al tamaño del panel en `paintComponent()`; si la imagen no existe queda el color verde base.

Validaciones:

- El nombre no puede estar vacío.
- Los nombres deben ser diferentes.
- Las fichas deben ser un número entero.
- El mínimo inicial es 10 fichas.
- Las fichas iniciales deben ser múltiplos de 5.

### 3.4 PanelMesa

Archivo: `PanelMesa.java`

Es el panel más importante de la interfaz. Se encarga de:

- Dibujar la mesa, las cartas, las fichas, el pozo y el repartidor.
- Mostrar el nombre, las fichas, la apuesta y el estado de cada jugador (retirado o all in).
- Mostrar el turno actual y la fase de la mano.
- Recibir los clics de los botones mediante `ActionListener`.
- Avanzar las fases comunitarias con un ciclo sobre `avanzarFase()` cuando la ronda termina.
- Mostrar el resumen de los botes (principal y paralelos) y el final de la partida.
- Cuando la partida termina, guardar al ganador en la base de datos con `registrarResultado()` antes de volver al menú.

Cómo se dibuja la mesa en `paintComponent(Graphics g)`:

- La imagen `mesa.png` se estira a todo el panel.
- Las 5 cartas comunitarias van al centro, en una fila de casillas (las que aún no se reparten se ven como marcos vacíos).
- Los jugadores se reparten en dos filas: la inferior lleva `(n+1)/2` y la superior el resto, de modo que con 2 jugadores hay uno arriba y uno abajo y con 3 van dos abajo y uno arriba. Cada jugador muestra sus dos cartas (tapadas salvo el turno actual o el showdown), la ficha de dealer si le toca y una caja con nombre, fichas y apuesta, o `retirado` / `all in`.
- La apuesta (`Pozo: X (apuesta: Y)`) va al costado derecho de las cartas comunitarias, con letra más pequeña; el resumen de botes ocupa ese mismo lugar al terminar la mano.
- La barra superior muestra la fase, el turno y cuánto falta igualar.

Los cuatro botones de acción pasan por un mismo método, `hacerAccion()`, que llama al motor. Las validaciones de la subida (rango y múltiplos de 5) las hace `MotorPartida`; el panel solo muestra el mensaje que devuelve.

Botones:

| Botón | Acción |
|---|---|
| `igualar` | Iguala la apuesta actual o pasa si no hay nada pendiente. Si no alcanzan las fichas, el jugador queda all in. |
| `subir` | Pide el total de la nueva apuesta. Se deshabilita si no alcanza para la subida mínima. |
| `all in` | Apuesta todas las fichas del jugador. |
| `retirarse` | Retira al jugador actual de la mano. |
| `siguiente mano` | Prepara la siguiente mano o vuelve al menú si la partida terminó. |
| `menu` | Pregunta si se quiere abandonar la partida y volver al menú. |

### 3.5 GestorImagenes

Archivo: `GestorImagenes.java`

Carga todas las imágenes una sola vez, al crearse, con `ImageIO`. No usa diccionarios.

Recibe el `BaseDatos` y lee de él el catálogo: para cada carta consulta la tabla `cartas` (el código es el índice del arreglo `Image[64]` y la columna `archivo` da el nombre del PNG). Las rutas de mesa, reverso, ficha y dealer son fijas: `poker/imagenes/` más el nombre:

```java
for (RegistroCarta registro : baseDatos.getCartas()) {
    cartas[registro.codigo()] = cargar(CARPETA + registro.archivo());
}
```

Si una imagen no existe queda en `null` y el panel no la dibuja; los paneles tienen un color base para ese caso. Esto permite que el juego funcione aunque la base falle (las consultas retornan listas vacías o `null`). La explicación de la codificación está en la sección 2 de [DOCUMENTACION.md](DOCUMENTACION.md) y el detalle de la base en [BASE_DE_DATOS.md](BASE_DE_DATOS.md).

## 4. Comunicación con la lógica

La interfaz usa `MotorPartida` de esta forma:

- El menú crea el motor y entrega los nombres y las fichas iniciales.
- `PanelMesa` llama a `iniciarMano()` al comenzar.
- Cada botón llama a `igualar()`, `subir()`, `allIn()` o `retirarse()`.
- Cuando la cola de turnos queda vacía, la interfaz llama a `avanzarFase()`.
- Si todos están all in, la cola sigue vacía después de repartir y la interfaz avanza sola hasta el showdown.
- Al terminar la mano, la interfaz dibuja las líneas de `getResumenBotes()`.
- Al terminar la mano, la interfaz llama a `siguienteMano()`.
- Cuando la partida termina, la interfaz guarda al ganador en la base de datos con `registrarResultado()`.
- El menú lee el histórico de victorias con `getVictorias()` y lo refresca al volver a él.
- La interfaz lee el estado con getters como `getJugadores()`, `getPozo()`, `getFase()`, `getJugadorActual()` y `getMesa()`.

La lógica no conoce Swing, botones, imágenes ni base de datos. Esto mantiene el motor fácil de probar y de explicar.

## 5. Flujo de una partida

1. Se abre el menú.
2. Se eligen los jugadores y sus fichas.
3. Se crea la partida y se reparten las cartas.
4. Se muestra la mano del jugador activo.
5. El jugador elige igualar, subir, all in o retirarse.
6. Las fichas del jugador se descuentan y se suman al pozo dentro del motor.
7. Si la ronda termina, se avanza al flop, turn o river.
8. Si queda un solo jugador, gana sin showdown.
9. Si hay showdown, se revelan las manos y se muestra la mejor jugada.
10. Se reparten el bote principal y los botes paralelos, y se habilita la siguiente mano.
11. Cuando queda un solo jugador, se muestra el ganador, se guarda en la base de datos y se vuelve al menú, que ya muestra el histórico actualizado.

## 6. Avance automático de fases

Cuando la ronda de apuestas termina (`isRondaTerminada()`) el panel avanza de fase con un ciclo simple sobre `avanzarFase()`: se reparten flop, turn y river hasta el showdown o hasta quedar un solo jugador. No hay `Timer`, hilos ni `Thread.sleep()`: el ciclo termina solo porque cada `avanzarFase()` repone la cola de turnos o cierra la mano.

Si todos los jugadores están all in nadie puede actuar, la cola queda vacía en cada fase y el ciclo reparte todas las cartas comunitarias seguidas hasta el showdown.

## 7. Resolución y escalado

La ventana mide 1280x720, arranca maximizada y admite un mínimo de 1024x600.

- Cartas, cajas y fichas se dibujan con un factor `escala = min(ancho/1280, alto/720)`, de modo que el diseño se mantiene proporcional al tamaño real.
- Los textos también escalan: la barra de estado y las cajas de jugador usan `15 * escala` y el pozo `12 * escala`.
- La imagen de la mesa se estira al tamaño del panel y la usa también el menú como fondo.
- En modo ventana se puede redimensionar la ventana.

## 8. Imágenes

Todas las imágenes están en una sola carpeta: `poker/imagenes/`. Son PNG y se suben al repositorio, generadas al tamaño recomendado de esta guía y con el mismo nombre que usa la base de datos (el código binario, para las cartas).

### 8.1 Mesa y elementos generales

| Archivo | Tamaño recomendado | Uso |
|---|---:|---|
| `mesa.png` | 1920x1080 | Fondo del tablero y del menú |
| `reverso.png` | 600x840 | Reverso de las cartas |
| `ficha.png` | 256x256 | Ficha única; los valores se dibujan con texto |
| `dealer.png` | 128x128 | Botón del repartidor |

Se recomienda no incluir textos, botones ni cartas dentro de `mesa.png`.

### 8.2 Cartas

Tamaño recomendado: **600x840 px**, proporción 5:7, PNG con canal alpha.

El nombre de cada carta es su **código binario de 6 bits** más `.png`:

```text
 v v v v p p .png
 └ valor ┘ └ palo
```

- Los 4 primeros dígitos son el valor: del 2 (`0010`) a la K (`1101`) y el As (`1110`).
- Los 2 últimos dígitos son el palo: `00` diamantes, `01` corazones, `10` picas, `11` tréboles.

Tabla completa de las 52 cartas:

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

La explicación completa de la codificación está en la sección 2 de [DOCUMENTACION.md](DOCUMENTACION.md).

### 8.3 Cantidad total de imágenes

- 52 cartas.
- 1 reverso.
- 1 mesa.
- 1 ficha.
- 1 botón de repartidor.

Total: 56 imágenes, todas incluidas en el repositorio. No se necesitan avatares ni retratos de jugadores.

## 9. Compilación y ejecución

Desde la raíz del proyecto:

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

El juego debe ejecutarse desde la raíz del proyecto para que encuentre `poker/imagenes/`.

También se puede ejecutar el jar ya generado con `java -jar pokercillo.jar`. En Windows está `pokercillo.exe`, que abre ese mismo jar usando la carpeta del proyecto como directorio de trabajo; los pasos están en el [README](../README.md).

## 10. Pruebas realizadas

- Partidas de 2, 3, 4 y 6 jugadores.
- Igualar, subir, re-subir, all in y retirarse.
- Todos los jugadores all in: la mesa avanza sola hasta el showdown.
- Resumen con bote principal y botes paralelos.
- Las 52 cartas se cargan desde la tabla `cartas` de la base de datos (el código binario es el índice del arreglo de imágenes).
- El menú muestra el histórico de victorias y se refresca al volver de una partida terminada.
- Al terminar una partida, el ganador queda guardado en la tabla `resultados`.
- Rondas completas hasta showdown.
- Reparto de pozo y empate.
- Eliminación de jugadores y final de partida.
- Cambio de mano y rotación del repartidor.
- Menú con validación de nombres, fichas y múltiplos de 5.
- Ciclo de fases: con todos all in, la mano avanza sola hasta el showdown.
- Compilación con `javac -Xlint:all` sin advertencias.

## 11. Limitaciones

- Todos los jugadores juegan en el mismo computador.
- No hay inteligencia artificial.
- La base de datos guarda el ganador y las fichas finales de cada partida, no el detalle mano por mano.
- No se quema una carta antes del flop, turn o river.
- La privacidad es limitada porque todos comparten la misma pantalla.
- La configuración de ciegas sigue fija en 5 y 10.

Estas limitaciones se pueden ampliar después sin cambiar la separación entre lógica e interfaz.
