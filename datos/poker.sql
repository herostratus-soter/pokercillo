-- ============================================================================
-- Muestra legible de la base de datos del juego (datos/poker.db).
-- El .db lo crea BaseDatos en el primer arranque: estas sentencias son las
-- mismas que ejecuta el programa. Sirve para revisar el esquema y los datos
-- desde GitHub; el juego siempre trabaja sobre poker.db.
-- ============================================================================

CREATE TABLE IF NOT EXISTS cartas (
    codigo  INTEGER PRIMARY KEY,   -- numero de 6 bits: (valor << 2) | palo
    nombre  TEXT NOT NULL,         -- "As de treboles"
    archivo TEXT NOT NULL          -- "111011.png", el codigo escrito en texto
);

-- Las 52 cartas del catalogo (una por carta)
INSERT INTO cartas (codigo, nombre, archivo) VALUES (8, '2 de diamantes', '001000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (9, '2 de corazones', '001001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (10, '2 de picas', '001010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (11, '2 de treboles', '001011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (12, '3 de diamantes', '001100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (13, '3 de corazones', '001101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (14, '3 de picas', '001110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (15, '3 de treboles', '001111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (16, '4 de diamantes', '010000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (17, '4 de corazones', '010001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (18, '4 de picas', '010010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (19, '4 de treboles', '010011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (20, '5 de diamantes', '010100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (21, '5 de corazones', '010101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (22, '5 de picas', '010110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (23, '5 de treboles', '010111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (24, '6 de diamantes', '011000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (25, '6 de corazones', '011001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (26, '6 de picas', '011010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (27, '6 de treboles', '011011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (28, '7 de diamantes', '011100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (29, '7 de corazones', '011101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (30, '7 de picas', '011110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (31, '7 de treboles', '011111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (32, '8 de diamantes', '100000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (33, '8 de corazones', '100001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (34, '8 de picas', '100010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (35, '8 de treboles', '100011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (36, '9 de diamantes', '100100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (37, '9 de corazones', '100101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (38, '9 de picas', '100110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (39, '9 de treboles', '100111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (40, '10 de diamantes', '101000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (41, '10 de corazones', '101001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (42, '10 de picas', '101010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (43, '10 de treboles', '101011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (44, 'J de diamantes', '101100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (45, 'J de corazones', '101101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (46, 'J de picas', '101110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (47, 'J de treboles', '101111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (48, 'Q de diamantes', '110000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (49, 'Q de corazones', '110001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (50, 'Q de picas', '110010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (51, 'Q de treboles', '110011.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (52, 'K de diamantes', '110100.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (53, 'K de corazones', '110101.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (54, 'K de picas', '110110.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (55, 'K de treboles', '110111.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (56, 'As de diamantes', '111000.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (57, 'As de corazones', '111001.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (58, 'As de picas', '111010.png');
INSERT INTO cartas (codigo, nombre, archivo) VALUES (59, 'As de treboles', '111011.png');

CREATE TABLE IF NOT EXISTS resultados (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha           TEXT NOT NULL,     -- "2026-12-13"
    ganador         TEXT NOT NULL,
    fichas_finales  INTEGER NOT NULL
);

-- Historial de partidas ganadas (se llena al terminar cada partida)
INSERT INTO resultados (id, fecha, ganador, fichas_finales) VALUES (1, '2026-12-13', 'Ana', 1500);
INSERT INTO resultados (id, fecha, ganador, fichas_finales) VALUES (2, '2026-12-13', 'Ana', 900);
INSERT INTO resultados (id, fecha, ganador, fichas_finales) VALUES (3, '2026-12-13', 'Beto', 700);
