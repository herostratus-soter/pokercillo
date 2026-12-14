package datos;

// una fila de la tabla cartas de la base de datos
// codigo es el numero de 6 bits igual que en logica.Carta: (valor << 2) | palo
public record RegistroCarta(int codigo, String nombre, String archivo) {
}