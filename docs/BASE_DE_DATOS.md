# Base de datos: SQLite en Poker Destilado

## 1. Qué se usa

El proyecto incluye una base **SQLite** ya lista en el archivo `poker.db` de la raíz. Se accede desde Java con **JDBC** usando el driver `sqlite-jdbc-3.55.0.0.jar` de `lib/`. SQLite es embebido: no necesita servidor y toda la base vive en un solo archivo.

La base **solo se lee** durante el juego. No se crean tablas, no se insertan datos y no se guarda historial.

## 2. Esquema

Una sola tabla, `cartas`:

```sql
CREATE TABLE cartas (
    codigo  INTEGER PRIMARY KEY,   -- número de 6 bits: (valor << 2) | palo
    nombre  TEXT NOT NULL,         -- "As de treboles"
    archivo TEXT NOT NULL          -- "111011.png"
);
```

Contiene las 52 cartas de la baraja. El código coincide con el de `logica.Carta`.

## 3. Uso desde Java

`poker/datos/BaseDatos.java` tiene un único método:

```java
public List<RegistroCarta> getCartas()
```

Ejecuta un `SELECT codigo, nombre, archivo FROM cartas ORDER BY codigo` con `Statement` y try-with-resources. `RegistroCarta` es un `record` que representa una fila. Si la consulta falla, retorna una lista vacía sin escribir errores en consola.

`GestorImagenes` recorre esa lista y carga cada imagen como `ImageIcon`; el código de la carta es el índice del arreglo `cartas[64]`.

## 4. Cómo se inspecciona

Con la CLI `sqlite3`:

```bash
sqlite3 poker.db
sqlite> SELECT * FROM cartas WHERE codigo = 59;
sqlite> SELECT COUNT(*) FROM cartas;
sqlite> .schema
sqlite> .quit
```

Ejemplo de filas:

| codigo | nombre | archivo |
|---:|---|---|
| 8 | 2 de diamantes | 001000.png |
| 59 | As de treboles | 111011.png |

También se puede abrir con un programa gráfico como DB Browser for SQLite.

## 5. Limitaciones

- No guarda partidas ni historial: solo el catálogo de cartas.
- Si se borra `poker.db` no se cargan las imágenes de las cartas; el juego no la regenera.
- La ruta del archivo es fija (`poker.db` en la raíz del proyecto).
