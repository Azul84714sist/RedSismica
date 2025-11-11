package dominio;

import java.sql.*;

public class AlcanceSismo {
    private int idAlcance;
    private String nombre;
    private String descripcion;

    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }

    public static AlcanceSismo obtenerPorId(int id) {
        AlcanceSismo a = null;
        String sql = "SELECT * FROM AlcanceSismo WHERE id_alcance = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                a = new AlcanceSismo();
                a.idAlcance = rs.getInt("id_alcance");
                a.nombre = rs.getString("nombre");
                a.descripcion = rs.getString("descripcion");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener AlcanceSismo: " + e.getMessage());
        }
        return a;
    }
}
