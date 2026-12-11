# Poker Destilado

Juego de póker Texas Hold'em para 2 a 6 jugadores humanos en un solo computador. Está hecho en Java con Swing y no usa librerías externas.

El proyecto separa la lógica del juego de la interfaz gráfica:

- `poker/logica`: reglas, baraja, jugadores, jugadas y motor de la partida.
- `poker/interfaz`: ventana, menú, mesa, sonido y animaciones.
- `poker/imagenes`: PNG de las cartas y de la mesa.
- `poker/audio`: sonidos WAV opcionales.

Cada carta se guarda en un número de 6 bits: los 4 de la izquierda son el valor y los 2 de la derecha el palo. La imagen de cada carta se llama igual que su código, por ejemplo `111011.png` es el As de tréboles.

## Requisitos

- Java 21.
- Sistema Arch Linux o CachyOS para el comando de instalación.
- No se necesitan librerías externas.

Instalación del JDK:

```bash
sudo pacman -S --needed jdk21-openjdk
```

También se puede activar el entorno preparado:

```bash
source /mnt/terabyte/desarrollo/vm-containers-envs/envs/java_poker/activar.sh
```

## Compilar y ejecutar

Desde la raíz del proyecto:

```bash
./compilar.sh
./ejecutar.sh
```

También se puede hacer manualmente:

```bash
mkdir -p out
javac -Xlint:all -d out poker/logica/*.java poker/interfaz/*.java
java -cp out interfaz.Main
```

## Controles

- El menú permite elegir entre 2 y 6 jugadores.
- Cada jugador escribe su nombre y sus fichas iniciales.
- Las fichas iniciales deben ser mayores o iguales a 10 y múltiplos de 5.
- En la mesa se usan los botones `igualar`, `subir`, `all in`, `retirarse` y `siguiente mano`.
- Solo se ve la mano del jugador activo. En el showdown se revelan las manos que siguen en la mano.
- `F11` alterna la pantalla completa.
- `ESC` sale de la pantalla completa.
- El botón `sonido` activa o desactiva la música y los efectos.

## Reglas implementadas

- Baraja de 52 cartas.
- De 2 a 6 jugadores.
- Dos cartas privadas por jugador.
- Cinco cartas comunitarias: flop, turn y river.
- Ciegas pequeña y grande de 5 y 10 fichas.
- Acciones: igualar o pasar, subir, all in y retirarse.
- Si un jugador no puede igualar, queda all in con lo que tiene y sigue en la mano.
- Bote principal y botes paralelos: un jugador all in solo puede ganar de cada rival lo mismo que él apostó; el resto vuelve a quien lo puso o se juega entre los demás.
- Gana la mejor combinación de 5 cartas entre las 7 disponibles. Los palos no desempatan.
- Si hay empate, el bote se reparte.
- Un jugador queda eliminado cuando se queda sin fichas.
- La partida termina cuando queda un solo jugador.
- Al terminar, se puede volver al menú principal.

Simplificaciones:

- No hay inteligencia artificial.
- No se quema una carta antes del flop, turn o river.
- Un all in menor a la subida mínima reabre la ronda de apuestas.

## Imágenes y sonido

El juego funciona sin imágenes usando dibujos provisionales. Para usar el arte definitivo, coloca los archivos en:

```text
poker/imagenes/
├── 001000.png ... 111011.png    las 52 cartas, con su codigo binario
├── reverso.png
├── mesa.png
├── ficha.png
├── dealer.png
└── fondo_menu.png

poker/audio/
├── ambiente.wav
├── repartir.wav
├── ficha.wav
└── ganar.wav
```

La tabla con el nombre de cada carta está en [docs/INTERFAZ.md](docs/INTERFAZ.md).

## Documentación

- [Documentación de la lógica y de la codificación binaria](docs/DOCUMENTACION.md)
- [Documentación de la interfaz](docs/INTERFAZ.md)

## Estructura

```text
proyecto_cartas/
├── poker/
│   ├── logica/
│   ├── interfaz/
│   ├── imagenes/
│   └── audio/
├── docs/
├── compilar.sh
├── ejecutar.sh
└── README.md
```

La carpeta `out/` se crea al compilar y se puede borrar.
