# Poker Destilado

Juego de póker Texas Hold'em para 2 a 6 jugadores humanos en un solo computador. Está hecho en Java con Swing; su única librería externa es el driver JDBC de SQLite, que ya viene incluido en `lib/`.

El proyecto separa la lógica del juego de la interfaz gráfica:

- `poker/logica`: reglas, baraja, jugadores, jugadas y motor de la partida.
- `poker/interfaz`: ventana, menú y mesa.
- `poker/datos`: acceso a la base de datos SQLite (catálogo de cartas e histórico).
- `poker/imagenes`: PNG de las cartas y de la mesa.

Cada carta se guarda en un número de 6 bits: los 4 de la izquierda son el valor y los 2 de la derecha el palo. La imagen de cada carta se llama igual que su código, por ejemplo `111011.png` es el As de tréboles. La base de datos guarda ese mismo código en su tabla `cartas`, junto con el nombre, el archivo y el valor de cada carta.

## Requisitos

- Java 21 (Linux o Windows).
- Sistema Arch Linux o CachyOS para el comando de instalación.
- La única librería (driver JDBC de SQLite) ya está en `lib/`; no hay que descargar nada.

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
javac -Xlint:all -cp "lib/*" -d out poker/logica/*.java poker/interfaz/*.java poker/datos/*.java
java -cp "out:lib/*" interfaz.Main
```

`compilar.sh` además genera `pokercillo.jar` (las clases compiladas) y, si está instalado el compilador cruzado `mingw-w64-gcc`, regenera el lanzador `pokercillo.exe`.

### Windows

El repositorio ya trae `pokercillo.exe`, así que no hay que compilar nada:

1. Descarga el ZIP del repositorio y descomprímelo.
2. Verifica que tengas Java 21 instalado (`java -version`).
3. Doble clic en `pokercillo.exe`.

El lanzador abre `pokercillo.jar` usando la carpeta del proyecto como directorio de trabajo, por eso encuentra `poker/imagenes/` y puede crear `datos/poker.db` la primera vez. En Linux se sigue usando `./compilar.sh` y `./ejecutar.sh`.

## Controles

- El menú permite elegir entre 2 y 6 jugadores.
- Cada jugador escribe su nombre y sus fichas iniciales.
- Las fichas iniciales deben ser mayores o iguales a 10 y múltiplos de 5.
- En la mesa se usan los botones `igualar`, `subir`, `all in`, `retirarse` y `siguiente mano`.
- Solo se ve la mano del jugador activo. En el showdown se revelan las manos que siguen en la mano.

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

## Imágenes

Las 56 imágenes PNG ya están incluidas en `poker/imagenes/`. Para usar arte propio, reemplaza los archivos manteniendo los mismos nombres:

```text
poker/imagenes/
├── 001000.png ... 111011.png    las 52 cartas, con su codigo binario
├── reverso.png
├── mesa.png
├── ficha.png
└── dealer.png
```

La tabla con el nombre de cada carta está en [docs/INTERFAZ.md](docs/INTERFAZ.md).

## Base de datos

El juego usa SQLite (archivo `datos/poker.db`, se crea solo la primera vez) a través de JDBC. La base complementa al juego sin de ella depender:

- `cartas`: las 52 cartas con su código de 6 bits, nombre y archivo.
- `resultados`: el histórico de partidas ganadas; el menú muestra las victorias por jugador.

Si la base falla, el juego sigue con su color base. Los detalles están en [docs/BASE_DE_DATOS.md](docs/BASE_DE_DATOS.md).

En `datos/` viajan dos muestras versionadas: `poker.db` (la base lista para abrir, con el historial de ejemplo que muestra el menú) y `poker.sql` (las mismas tablas y filas en texto, para revisarlas desde GitHub). Si se borran, el juego las vuelve a crear solo al arrancar. Ojo: la carpeta `datos/` de la base no es el paquete `poker/datos/` del código.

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
├── datos/                poker.db y poker.sql (muestra versionada)
├── docs/
├── informe/              informe_poker.pdf
├── windows/              launcher.c del ejecutable
├── compilar.sh
├── ejecutar.sh
├── pokercillo.jar        clases compiladas (lo genera compilar.sh)
├── pokercillo.exe        lanzador para Windows
└── README.md
```

La carpeta `out/` se crea al compilar y se puede borrar.
