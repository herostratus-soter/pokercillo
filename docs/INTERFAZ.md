# Documentación de la interfaz gráfica

## 1. Descripción general

La interfaz gráfica está hecha con Swing, usando paneles y botones con `ActionListener`. Su función es mostrar el juego que administra `MotorPartida` y permitir que todos los jugadores jueguen en el mismo computador, sin inteligencia artificial.

Características principales:

- De 2 a 6 jugadores humanos.
- Solo se ve la mano del jugador activo.
- En el showdown se revelan las manos de los jugadores que siguen en la mano.
- Pantalla completa con resolución lógica de 1920x1080.
- Animaciones de reparto, cartas comunitarias, fichas y ganador.
- Música y efectos opcionales en formato WAV.
- El juego funciona aunque las imágenes o los audios no existan, usando dibujos provisionales.
- Al finalizar una partida se puede volver al menú principal.

## 2. Estructura de la interfaz

```text
poker/interfaz/
├── Main.java
├── VentanaPoker.java
├── PanelMenu.java
├── PanelMesa.java
├── GestorImagenes.java
└── ReproductorAudio.java
```

La lógica está separada en `poker/logica`. La interfaz no modifica directamente las listas, las manos ni las fichas: solo llama a los métodos públicos de `MotorPartida` y dibuja el estado que devuelve.

## 3. Clases de la interfaz

### 3.1 Main

Archivo: `Main.java`

Es el punto de entrada. Crea `VentanaPoker` dentro del hilo de eventos de Swing.

### 3.2 VentanaPoker

Archivo: `VentanaPoker.java`

Responsabilidades:

- Crear la ventana principal.
- Crear una sola vez el `GestorImagenes` y el `ReproductorAudio` que comparten los paneles.
- Cambiar entre el menú y la mesa con `CardLayout`.
- Iniciar una partida con los datos del menú.
- Controlar la pantalla completa y el modo ventana.
- Detener el audio y las animaciones al volver al menú.

Teclas:

- `F11`: alterna pantalla completa.
- `ESC`: sale de pantalla completa.

### 3.3 PanelMenu

Archivo: `PanelMenu.java`

Es el menú inicial. Permite:

- Elegir la cantidad de jugadores entre 2 y 6.
- Escribir el nombre de cada jugador.
- Escribir las fichas iniciales de cada jugador.
- Iniciar la partida.
- Salir del programa.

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
- Ejecutar las animaciones con `javax.swing.Timer`.
- Mostrar el resumen de los botes (principal y paralelos) y el final de la partida.

Los cuatro botones de acción pasan por un mismo método, `hacerAccion()`, que llama al motor y lanza la animación de fichas. Las validaciones de la subida (rango y múltiplos de 5) las hace `MotorPartida`; el panel solo muestra el mensaje que devuelve.

Botones:

| Botón | Acción |
|---|---|
| `igualar` | Iguala la apuesta actual o pasa si no hay nada pendiente. Si no alcanzan las fichas, el jugador queda all in. |
| `subir` | Pide el total de la nueva apuesta. Se deshabilita si no alcanza para la subida mínima. |
| `all in` | Apuesta todas las fichas del jugador. |
| `retirarse` | Retira al jugador actual de la mano. |
| `siguiente mano` | Prepara la siguiente mano o vuelve al menú si la partida terminó. |
| `menu` | Pregunta si se quiere abandonar la partida y volver al menú. |
| `sonido` | Activa o desactiva la música y los efectos. |

### 3.5 GestorImagenes

Archivo: `GestorImagenes.java`

Carga todas las imágenes una sola vez, al crearse, con `ImageIO`. No usa diccionarios.

Las 52 cartas se cargan con dos ciclos (valores y palos) y se guardan en un arreglo `Image[64]`. El índice de cada carta es su código binario de 6 bits, y el nombre del archivo es ese mismo código escrito como texto:

```java
for (int valor = 2; valor <= Carta.AS; valor++) {
    for (int palo = 0; palo < 4; palo++) {
        Carta carta = new Carta(valor, palo);
        cartas[carta.getCodigo()] = cargar(carta.getNombreArchivo());
    }
}
```

Si una imagen no existe queda en `null` y el panel dibuja una carta, una ficha o una mesa provisional. Esto permite probar la interfaz antes de tener todo el arte.

### 3.6 ReproductorAudio

Archivo: `ReproductorAudio.java`

Reproduce archivos WAV con `javax.sound.sampled.Clip`.

- La música de ambiente se reproduce en bucle.
- Los efectos se reproducen una vez.
- Si el archivo no existe, no se muestra ningún error.
- El botón `sonido` cambia entre activado y silenciado.

## 4. Comunicación con la lógica

La interfaz usa `MotorPartida` de esta forma:

- El menú crea el motor y entrega los nombres y las fichas iniciales.
- `PanelMesa` llama a `iniciarMano()` al comenzar.
- Cada botón llama a `igualar()`, `subir()`, `allIn()` o `retirarse()`.
- Cuando la cola de turnos queda vacía, la interfaz llama a `avanzarFase()`.
- Si todos están all in, la cola sigue vacía después de repartir y la interfaz avanza sola hasta el showdown.
- Al terminar la mano, la interfaz dibuja las líneas de `getResumenBotes()`.
- Al terminar la mano, la interfaz llama a `siguienteMano()`.
- La interfaz lee el estado con getters como `getJugadores()`, `getPozo()`, `getFase()`, `getJugadorActual()` y `getMesa()`.

La lógica no conoce Swing, botones, imágenes ni animaciones. Esto mantiene el motor fácil de probar y de explicar.

## 5. Flujo de una partida

1. Se abre el menú.
2. Se eligen los jugadores y sus fichas.
3. Se crea la partida y se reparten las cartas.
4. Se muestra la mano del jugador activo.
5. El jugador elige igualar, subir, all in o retirarse.
6. Se animan las fichas hacia el pozo.
7. Si la ronda termina, se avanza al flop, turn o river.
8. Si queda un solo jugador, gana sin showdown.
9. Si hay showdown, se revelan las manos y se muestra la mejor jugada.
10. Se reparten el bote principal y los botes paralelos, y se habilita la siguiente mano.
11. Cuando queda un solo jugador, se muestra el ganador y se vuelve al menú.

## 6. Animaciones

Las animaciones usan un `Timer` de Swing. No se usan hilos manuales ni `Thread.sleep()`.

Se anima lo siguiente:

- Reparto de cartas desde el centro hacia los jugadores.
- Aparición del flop, turn y river.
- Movimiento de fichas hacia el pozo.
- Movimiento del pozo hacia el ganador.
- Aparición del resultado de la mano.

Mientras hay una animación activa, los botones de acción se deshabilitan para evitar acciones dobles.

La animación se calcula con tiempo real, no con una cantidad fija de cuadros. Así termina en el tiempo previsto incluso si el computador dibuja pocos cuadros por segundo.

## 7. Resolución y escalado

La interfaz usa una resolución lógica de 1920x1080.

- El tablero se dibuja en ese tamaño lógico.
- Las cartas, fichas, textos y botones se escalan según el tamaño real de la ventana.
- Si la pantalla tiene otra proporción, se agregan bandas negras para no deformar la mesa.
- En pantalla completa se usa el monitor principal.
- En modo ventana se puede redimensionar la ventana.

## 8. Imágenes necesarias

Todas las imágenes van en una sola carpeta: `poker/imagenes/`. Son PNG.

### 8.1 Mesa y elementos generales

| Archivo | Tamaño recomendado | Uso |
|---|---:|---|
| `mesa.png` | 1920x1080 | Fondo del tablero |
| `reverso.png` | 600x840 | Reverso de las cartas |
| `ficha.png` | 256x256 | Ficha única; los valores se dibujan con texto |
| `dealer.png` | 128x128 | Botón del repartidor |
| `fondo_menu.png` | 1920x1080 | Opcional |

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
- 1 fondo de menú opcional.

No se necesitan avatares ni retratos de jugadores.

## 9. Audio opcional

Archivos WAV recomendados:

```text
poker/audio/ambiente.wav
poker/audio/repartir.wav
poker/audio/ficha.wav
poker/audio/ganar.wav
```

El juego funciona sin estos archivos. No se usa MP3 para evitar librerías externas.

## 10. Compilación y ejecución

Desde la raíz del proyecto:

```bash
./compilar.sh
./ejecutar.sh
```

Manualmente:

```bash
mkdir -p out
javac -Xlint:all -d out poker/logica/*.java poker/interfaz/*.java
java -cp out interfaz.Main
```

El juego debe ejecutarse desde la raíz del proyecto para que encuentre `poker/imagenes/` y `poker/audio/`.

## 11. Pruebas realizadas

- Partidas de 2, 3, 4 y 6 jugadores.
- Igualar, subir, re-subir, all in y retirarse.
- Todos los jugadores all in: la mesa avanza sola hasta el showdown.
- Resumen con bote principal y botes paralelos.
- Carga de una carta con nombre binario (`111011.png`).
- Rondas completas hasta showdown.
- Reparto de pozo y empate.
- Eliminación de jugadores y final de partida.
- Cambio de mano y rotación del repartidor.
- Menú con validación de nombres, fichas y múltiplos de 5.
- Animaciones y botones deshabilitados durante una animación.
- Ejecución sin imágenes y sin audio.
- Compilación con `javac -Xlint:all` sin advertencias.

## 12. Limitaciones

- Todos los jugadores juegan en el mismo computador.
- No hay inteligencia artificial.
- No se guardan partidas.
- No se quema una carta antes del flop, turn o river.
- La privacidad es limitada porque todos comparten la misma pantalla.
- La configuración de ciegas sigue fija en 5 y 10.

Estas limitaciones se pueden ampliar después sin cambiar la separación entre lógica e interfaz.
