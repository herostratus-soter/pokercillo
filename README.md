# Poker Destilado

Juego de póker Texas Hold'em para 2 a 6 jugadores humanos en un solo computador. Está hecho en Java 21 con Swing; su única librería externa es el driver JDBC de SQLite, incluido en `lib/`.

El proyecto separa la lógica de la interfaz:

- `poker/logica`: reglas, baraja, jugadores, jugadas y motor de la partida.
- `poker/interfaz`: ventana, menú y mesa, hechos con `JPanel`, `JLabel`, `JButton` e `ImageIcon`.
- `poker/datos`: lectura del catálogo de cartas desde la base de datos.
- `poker/imagenes`: PNG ya redimensionados para la interfaz.
- `poker.db`: base SQLite por defecto, con una sola tabla `cartas` de 52 filas.

Cada carta se guarda en un número de 6 bits: los 4 de la izquierda son el valor y los 2 de la derecha el palo. La imagen de cada carta lleva ese código como nombre, por ejemplo `111011.png` es el As de tréboles. La base de datos guarda ese mismo código, el nombre y el archivo de cada carta.

## Requisitos

- Java 21 (Linux o Windows).
- La única librería (driver JDBC de SQLite) ya está en `lib/`; no hay que descargar nada.

Instalación del JDK:

```bash
sudo pacman -S --needed jdk21-openjdk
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
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java
java -cp "out:lib/*" interfaz.Main
```

`compilar.sh` además genera `pokercillo.jar` y, si está instalado el compilador cruzado `mingw-w64-gcc`, regenera `pokercillo.exe`.

### Windows

El repositorio ya trae `pokercillo.exe`:

1. Descarga el ZIP del repositorio y descomprímelo.
2. Verifica que tengas Java 21 instalado (`java -version`).
3. Doble clic en `pokercillo.exe`.

El lanzador usa la carpeta del proyecto como directorio de trabajo, por eso encuentra `poker/imagenes/`, `poker.db` y `lib/`. En Linux se usa `./compilar.sh` y `./ejecutar.sh`.

## Controles

- El menú permite elegir entre 2 y 6 jugadores.
- Cada jugador escribe su nombre y sus fichas iniciales.
- Las fichas iniciales deben ser mayores o iguales a 10 y múltiplos de 5.
- En la mesa se usan los botones `Igualar`, `Subir`, `All in`, `Retirarse` y `Siguiente mano`.
- Solo se ve la mano del jugador activo. En el showdown se revelan las manos que siguen en la mano.
- La ventana mide 1280x720 y no se redimensiona.

## Reglas implementadas

- Baraja de 52 cartas y de 2 a 6 jugadores.
- Dos cartas privadas por jugador y cinco cartas comunitarias: flop, turn y river.
- Ciegas pequeña y grande de 5 y 10 fichas.
- Acciones: igualar o pasar, subir, all in y retirarse.
- Si un jugador no puede igualar, queda all in con lo que tiene y sigue en la mano.
- Bote principal y botes paralelos: un jugador all in solo puede ganar de cada rival lo mismo que él apostó.
- Gana la mejor combinación de 5 cartas entre las 7 disponibles. Los palos no desempatan.
- Si hay empate, el bote se reparte.
- Un jugador queda eliminado cuando se queda sin fichas; la partida termina cuando queda uno.

Simplificaciones:

- No hay inteligencia artificial.
- No se quema una carta antes del flop, turn o river.
- Un all in menor a la subida mínima reabre la ronda de apuestas.

## Imágenes

Las 56 imágenes están en `poker/imagenes/` ya al tamaño de la interfaz:

```text
poker/imagenes/
├── 001000.png ... 111011.png    cartas de 90x126
├── reverso.png                  90x126
├── mesa.png                     1280x720
├── ficha.png                    40x40
└── dealer.png                   40x40
```

La tabla con el nombre de cada carta está en [docs/INTERFAZ.md](docs/INTERFAZ.md).

## Base de datos

El proyecto incluye `poker.db`, una base SQLite ya lista que solo se lee:

- Tabla `cartas`: las 52 cartas con `codigo`, `nombre` y `archivo`.

No se crean tablas ni se insertan datos al arrancar. `GestorImagenes` lee el archivo de cada carta desde esa tabla; si la base no está, no se muestran imágenes. Los detalles están en [docs/BASE_DE_DATOS.md](docs/BASE_DE_DATOS.md).

## Documentación

- [Documentación de la lógica y de la codificación binaria](docs/DOCUMENTACION.md)
- [Documentación de la interfaz](docs/INTERFAZ.md)
- [Documentación de la base de datos](docs/BASE_DE_DATOS.md)
- [Informe del proyecto (PDF)](informe/informe_poker.pdf)

## Estructura

```text
├── poker/
│   ├── logica/
│   ├── interfaz/
│   ├── datos/
│   └── imagenes/
├── lib/                  driver sqlite-jdbc
├── poker.db              base por defecto: tabla cartas
├── docs/
├── informe/              informe_poker.pdf
├── windows/              launcher.c del ejecutable
├── compilar.sh
├── ejecutar.sh
├── pokercillo.jar
├── pokercillo.exe
└── README.md
```

La carpeta `out/` se crea al compilar y se puede borrar.
