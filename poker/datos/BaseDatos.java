package datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import logica.Carta;

// base de datos sqlite del juego: un solo archivo, datos/poker.db
// tiene dos tablas:
//   cartas     las 52 cartas con su codigo de 6 bits, su nombre y su archivo
//   resultados el historial de partidas ganadas
//
// todos los metodos siguen el mismo patron:
//   1. abrir la conexion con DriverManager.getConnection(URL)
//   2. ejecutar sql (Statement para texto fijo, PreparedStatement para parametros)
//   3. cerrar todo con try-with-resources
//
// si algo falla solo se avisa por consola y se retorna una lista vacia o null;
// los paneles de la interfaz usan su color base cuando falta algo
public class BaseDatos {

    private static final String URL = "jdbc:sqlite:datos/poker.db";

    public BaseDatos() {
        new File("datos").mkdirs();

        // CREATE TABLE IF NOT EXISTS y INSERT OR IGNORE:
        // si las tablas y los datos ya existen, esta parte no los duplica
        try (Connection conexion = DriverManager.getConnection(URL)) {
            crearTablas(conexion);
            sembrarCartas(conexion);
        } catch (SQLException e) {
            System.out.println("no se pudo abrir la base de datos");
        }
    }

    private void crearTablas(Connection conexion) throws SQLException {
        try (Statement orden = conexion.createStatement()) {
            orden.executeUpdate("CREATE TABLE IF NOT EXISTS cartas ("
                    + "codigo INTEGER PRIMARY KEY,"
                    + "nombre TEXT NOT NULL,"
                    + "archivo TEXT NOT NULL)");

            orden.executeUpdate("CREATE TABLE IF NOT EXISTS resultados ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "fecha TEXT NOT NULL,"
                    + "ganador TEXT NOT NULL,"
                    + "fichas_finales INTEGER NOT NULL)");
        }
    }

    // siembra las 52 cartas con la misma codificacion binaria del juego:
    // el codigo se arma con (valor << 2) | palo y el archivo es ese codigo en texto
    private void sembrarCartas(Connection conexion) throws SQLException {
        try (PreparedStatement orden = conexion.prepareStatement(
                "INSERT OR IGNORE INTO cartas (codigo, nombre, archivo) VALUES (?, ?, ?)")) {

            for (int valor = 2; valor <= Carta.AS; valor++) {
                for (int palo = 0; palo < 4; palo++) {
                    Carta carta = new Carta(valor, palo);

                    orden.setInt(1, carta.getCodigo());
                    orden.setString(2, carta.toString());
                    orden.setString(3, carta.getNombreArchivo());
                    orden.executeUpdate();
                }
            }
        }
    }

    // las 52 cartas ordenadas por codigo
    public List<RegistroCarta> getCartas() {
        List<RegistroCarta> cartas = new ArrayList<>();

        try (Connection conexion = DriverManager.getConnection(URL);
             Statement orden = conexion.createStatement();
             ResultSet filas = orden.executeQuery(
                     "SELECT codigo, nombre, archivo FROM cartas ORDER BY codigo")) {

            while (filas.next()) {
                cartas.add(new RegistroCarta(
                        filas.getInt("codigo"),
                        filas.getString("nombre"),
                        filas.getString("archivo")));
            }
        } catch (SQLException e) {
            System.out.println("no se pudieron leer las cartas");
        }
        return cartas;
    }

    // guarda al ganador de una partida terminada; es el unico INSERT del juego
    public void registrarResultado(String ganador, int fichasFinales) {
        try (Connection conexion = DriverManager.getConnection(URL);
             PreparedStatement orden = conexion.prepareStatement(
                     "INSERT INTO resultados (fecha, ganador, fichas_finales) VALUES (?, ?, ?)")) {

            orden.setString(1, LocalDate.now().toString());
            orden.setString(2, ganador);
            orden.setInt(3, fichasFinales);
            orden.executeUpdate();
        } catch (SQLException e) {
            System.out.println("no se pudo guardar el resultado");
        }
    }

    // victorias por jugador, con mas victorias primero; la consulta usa GROUP BY
    public List<RegistroVictoria> getVictorias() {
        List<RegistroVictoria> victorias = new ArrayList<>();

        try (Connection conexion = DriverManager.getConnection(URL);
             Statement orden = conexion.createStatement();
             ResultSet filas = orden.executeQuery(
                     "SELECT ganador, COUNT(*) AS total FROM resultados GROUP BY ganador ORDER BY total DESC")) {

            while (filas.next()) {
                victorias.add(new RegistroVictoria(filas.getString("ganador"), filas.getInt("total")));
            }
        } catch (SQLException e) {
            System.out.println("no se pudo consultar el historial");
        }
        return victorias;
    }
}