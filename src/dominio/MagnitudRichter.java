package dominio;

import java.sql.*;

public class MagnitudRichter {
    private int idMagnitud;
    private String nombre;
    private String descripcion;

    public String getNombre() { return nombre; }

    public static MagnitudRichter obtenerPorId(int id) {
        MagnitudRichter m = null;
        String sql = "SELECT * FROM MagnitudRichter WHERE id_magnitud = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                m = new MagnitudRichter();
                m.idMagnitud = rs.getInt("id_magnitud");
                m.nombre = rs.getString("nombre");
                m.descripcion = rs.getString("descripcion");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener MagnitudRichter: " + e.getMessage());
        }
        return m;
    }
}
