package dominio;

import java.sql.*;

public class OrigenDeGeneracion {
    private int idOrigen;
    private String nombre;
    private String descripcion;

    public String getNombre() { return nombre; }

    public static OrigenDeGeneracion obtenerPorId(int id) {
        OrigenDeGeneracion o = null;
        String sql = "SELECT * FROM OrigenDeGeneracion WHERE id_origen = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                o = new OrigenDeGeneracion();
                o.idOrigen = rs.getInt("id_origen");
                o.nombre = rs.getString("nombre");
                o.descripcion = rs.getString("descripcion");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener OrigenDeGeneracion: " + e.getMessage());
        }
        return o;
    }
}
