# Base de datos: SQLite en Poker Destilado

## 1. Qué se usó y por qué

El proyecto guarda sus datos en **SQLite**, accedida desde Java con **JDBC** usando el driver oficial `sqlite-jdbc` (versión 3.55.0.0, incluida en `lib/`).

Razones para elegir SQLite:

- Es el motor de base de datos **más difundido del mundo**: está integrado en Android, iOS, macOS, Windows y todos los navegadores.
- Es **embebida**: no necesita servidor ni instalación. Toda la base de datos vive en un solo archivo (`datos/poker.db`), como un documento más del proyecto.
- Es **SQL de verdad**: se pueden hacer `SELECT`, `INSERT`, `JOIN` y `GROUP BY` reales, no simulaciones.
- En Java el camino estándar es **JDBC** (java.sql) con ese driver: una sola librería externa, que viene dentro del repositorio.

La alternativa "sin librerías" habría sido guardar los datos a mano en archivos de texto, y eso no es una base de datos: no tiene consultas, ni integridad, ni historial consultable.

## 2. Cómo complementa al juego (y cómo no)

La idea rectora es: **la base de datos complementa al juego, el juego no depende de la base de datos**.

| Parte del juego | ¿Depende de la BD? | Relación con la BD |
|---|---|---|
| Reglas, apuestas, botes (`logica/`) | No | La lógica no sabe que la BD existe. El motor de la partida no cambia. |
| Codificación binaria de las cartas | No | `Carta.java` sigue siendo la fuente de verdad: el código de 6 bits se calcula con `(valor << 2) \| palo`. La BD **cataloga** ese código, no lo reemplaza. |
| Carga de imágenes (`GestorImagenes`) | Sí | Lee de la BD el nombre del archivo de cada carta y la ruta de cada recurso. |
| Menú (`PanelMenu`) | Sí | Muestra el histórico de victorias consultando la tabla `resultados` con un `GROUP BY`. |
| Fin de partida (`PanelMesa`) | Sí | Al terminar una partida guarda una fila en `resultados` (fecha, ganador, fichas finales). |

La base de datos nunca rompe el juego: si una conexión falla, las consultas retornan listas vacías o `null` y los paneles dibujan su color base, sin imágenes. La lógica del juego no depende de la base.

En resumen, la BD aporta tres cosas que el juego antes no tenía:

1. **Un catálogo consultable de las 52 cartas** (código, nombre y archivo).
2. **Memoria persistente**: el historial de partidas ganadas sobrevive al cierre del programa.
3. **Consultas reales con SQL**: el histórico del menú sale de un `GROUP BY`, no de un ciclo en Java.

## 3. El archivo y su creación

La base de datos es el archivo `datos/poker.db`. Se crea **sola** la primera vez que se ejecuta el juego:

1. `BaseDatos` crea la carpeta `datos/` si no existe.
2. Abre la conexión `jdbc:sqlite:datos/poker.db` (SQLite crea el archivo si no existe).
3. Ejecuta `CREATE TABLE IF NOT EXISTS` para las dos tablas: si ya existen, no las toca.
4. Siembra los datos iniciales con `INSERT OR IGNORE`: en cada arranque intenta insertar, pero las filas cuya clave primaria ya existe (las 52 cartas) no se duplican. El historial de `resultados`, en cambio, sí crece con cada partida.

El archivo `datos/poker.db` lo genera el propio programa al arrancar, por eso se ignora como `out/`. Aun así el repositorio incluye dos muestras en `datos/`:

- `poker.db`: la base lista para abrir, con el historial de ejemplo que aparece en el menú.
- `poker.sql`: el mismo esquema y las mismas filas en texto (`CREATE TABLE` e `INSERT`), para revisarlas directamente desde GitHub.

Ninguna de las dos es la fuente de verdad: el esquema y la siembra de las 52 cartas viven en `BaseDatos.java`, y si los archivos se borran se regeneran al arrancar. Lo que también va al repositorio es el driver (`lib/`) y el código (`poker/datos/`).

## 4. Esquema de las tablas

```sql
CREATE TABLE cartas (
    codigo  INTEGER PRIMARY KEY,   -- el numero de 6 bits: (valor << 2) | palo
    nombre  TEXT NOT NULL,         -- "As de treboles"
    archivo TEXT NOT NULL          -- "111011.png", el codigo en texto
);

CREATE TABLE resultados (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha           TEXT NOT NULL,     -- "2026-12-12"
    ganador         TEXT NOT NULL,
    fichas_finales  INTEGER NOT NULL
);
```

Decisiones de diseño:

- **`cartas.codigo` es la clave primaria y es el código binario.** La tabla guarda la misma información que `Carta.java`, pero desde SQL se puede consultar: `SELECT nombre FROM cartas WHERE codigo = 13` retorna `3 de corazones`.
- **`cartas` guarda solo `codigo`, `nombre` y `archivo`**: el valor, el palo y el color se derivan del código (`>> 2`, `& 0b11`), guardarlos sería redundante.
- **Las imágenes NO se guardan dentro de la BD.** Guardar los PNG como `BLOB` hincharía el archivo (varios megas) y es una mala práctica: la BD solo guarda el catálogo de cartas y las imágenes se cargan desde `poker/imagenes/` con `ImageIO`. La BD organiza; los archivos pesan.
- **`resultados` solo guarda el resumen de cada partida** (quién ganó y con cuántas fichas), no mano por mano. Es el histórico leve que se muestra en el menú.

## 5. Cómo se implementa en Java (JDBC en lo mínimo)

El paquete nuevo es `poker/datos` (paquete `datos`), con tres archivos:

| Archivo | Qué es |
|---|---|
| `BaseDatos.java` | Toda el acceso a la base de datos: crear, sembrar, consultar y guardar. |
| `RegistroCarta.java` | Un `record`: una fila de la tabla `cartas`. |
| `RegistroVictoria.java` | Un `record`: una fila del histórico (`nombre`, `victorias`). |

Los `record` son una característica moderna de Java (desde la 16, el proyecto usa 21): son clases inmutables de una línea que solo transportan datos, ideales para filas de una consulta.

Patrones JDBC que se usan, y no otros:

```java
// 1. conexion: una por operacion, con try-with-resources que la cierra solo
try (Connection conexion = DriverManager.getConnection(URL)) { ... }

// 2. consulta con parametros (?): PreparedStatement, nunca concatenar texto
try (PreparedStatement orden = conexion.prepareStatement(
        "INSERT INTO resultados (fecha, ganador, fichas_finales) VALUES (?, ?, ?)")) {
    orden.setString(1, LocalDate.now().toString());
    orden.setString(2, ganador);
    orden.setInt(3, fichasFinales);
    orden.executeUpdate();
}

// 3. recorrido del resultado
while (filas.next()) {
    victorias.add(new RegistroVictoria(filas.getString("ganador"), filas.getInt("total")));
}
```

- **`DriverManager.getConnection("jdbc:sqlite:datos/poker.db")`** abre el archivo. Si el driver no está en el classpath lanza `SQLException`; `BaseDatos` la atrapa, avisa por consola y el juego sigue con su color base.
- **`PreparedStatement`** con `?` evita inyección SQL y convierte los tipos automáticamente.
- **`try-with-resources`** cierra conexión, `Statement` y `ResultSet` aunque ocurra un error: no hay `finally` a mano.
- **`executeUpdate()`** para `INSERT`/`CREATE`; **`executeQuery()`** para `SELECT`, que retorna un `ResultSet` cursor.

Métodos públicos de `BaseDatos`:

| Método | SQL que ejecuta | Quién lo usa |
|---|---|---|
| `getCartas()` | `SELECT ... FROM cartas ORDER BY codigo` | `GestorImagenes` al cargar las 52 imágenes. |
| `registrarResultado(ganador, fichas)` | `INSERT INTO resultados ...` | `PanelMesa` al terminar una partida. |
| `getVictorias()` | `SELECT ganador, COUNT(*) ... GROUP BY ganador ORDER BY total DESC` | `PanelMenu` para el histórico. |

La siembra de las cartas reutiliza la lógica existente: recorre valores 2..14 y palos 0..3 creando `Carta`, y guarda `getCodigo()`, `toString()` y `getNombreArchivo()`. Así la codificación binaria sigue definida en un solo lugar (`Carta.java`) y la BD nunca se desincroniza del juego.

## 6. Cómo se inspecta la base de datos

Como SQLite es un archivo estándar, se puede abrir con cualquier herramienta. Desde la terminal, con `sqlite3`:

```bash
sqlite3 datos/poker.db                          # abrir la base
sqlite> SELECT * FROM cartas WHERE codigo = 59; -- As de treboles
sqlite> SELECT nombre FROM cartas WHERE codigo = 13; -- 3 de corazones
sqlite> SELECT * FROM resultados ORDER BY id DESC LIMIT 5;
sqlite> SELECT ganador, COUNT(*) FROM resultados GROUP BY ganador;
sqlite> .schema                                 -- ver las tablas
sqlite> .quit
```

Ejemplo de las primeras filas de `cartas`:

| codigo | nombre | archivo |
|---:|---|---|
| 8 | 2 de diamantes | 001000.png |
| 9 | 3 de diamantes | 001100.png |
| 33 | 9 de corazones | 100101.png |
| 59 | As de treboles | 111011.png |

También se puede abrir `datos/poker.db` con interfaces gráficas como **DB Browser for SQLite** (en Arch: `sudo pacman -S sqlitebrowser`).

## 7. Pruebas realizadas

- Compilación con `javac -Xlint:all` sin advertencias, con el driver en el classpath.
- Primera ejecución: se crean `datos/`, las dos tablas y las 52 cartas.
- `codigo = 59` retorna `As de treboles` / `111011.png`, coherente con `Carta.java`.
- Reabrir la base de datos no duplica cartas (`INSERT OR IGNORE`; siguen en 52).
- `registrarResultado` + `getVictorias`: victorias registradas se consultan con `GROUP BY` en el orden correcto.
- `GestorImagenes` se construye con la BD disponible y sin imágenes PNG presentes (todo `null`, sin excepciones).
- Verificación del esquema con la CLI `sqlite3` (`.schema` y `SELECT`).
- Arranque completo del juego: la ventana abre y la BD se crea sola.
- Las pruebas se hicieron con un programa temporal fuera del proyecto y se borró la BD de prueba al terminar.

## 8. Limitaciones

- El histórico guarda solo ganador y fichas finales de cada partida, no el detalle de cada mano.
- No hay configuración de la BD desde el menú: la ruta del archivo es fija (`datos/poker.db`).
- La base no se sincroniza entre computadores: cada juego tiene su propia historia local.