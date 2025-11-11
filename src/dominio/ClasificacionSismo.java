package dominio;

import java.sql.*;

public class ClasificacionSismo {
    private int idClasificacion;
    private String nombre;
    private double kmProfundidadDesde;
    private double kmProfundidadHasta;

    public String getNombre() { return nombre; }

    public static ClasificacionSismo obtenerPorId(int id) {
        ClasificacionSismo c = null;
        String sql = "SELECT * FROM ClasificacionSismo WHERE id_clasificacion = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                c = new ClasificacionSismo();
                c.idClasificacion = rs.getInt("id_clasificacion");
                c.nombre = rs.getString("nombre");
                c.kmProfundidadDesde = rs.getDouble("kmProfundidadDesde");
                c.kmProfundidadHasta = rs.getDouble("kmProfundidadHasta");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ClasificacionSismo: " + e.getMessage());
        }
        return c;
    }
}
