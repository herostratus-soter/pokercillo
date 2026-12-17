package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// lee el catalogo de cartas de la base poker.db
public class BaseDatos {

    private static final String URL = "jdbc:sqlite:poker.db";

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
            return new ArrayList<>();
        }
        return cartas;
    }
}
