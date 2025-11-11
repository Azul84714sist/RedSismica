package dominio;

import java.sql.*;

public class EstacionSismologica {
    private int idEstacion;
    private String codigoEstacion;
    private String nombre; // opcional

    public EstacionSismologica(int idEstacion, String codigoEstacion, String nombre) {
        this.idEstacion = idEstacion;
        this.codigoEstacion = codigoEstacion;
        this.nombre = nombre;
    }

    public int getIdEstacion() { return idEstacion; }
    public String getCodigoEstacion() { return codigoEstacion; }
    public String getNombre() { return nombre; }

    public static EstacionSismologica obtenerPorId(int id) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT id_estacion, codigo_estacion, nombre FROM EstacionSismologica WHERE id_estacion = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int idE = rs.getInt("id_estacion");
                String codigo = rs.getString("codigo_estacion");
                String nombre = rs.getString("nombre");
                return new EstacionSismologica(idE, codigo, nombre);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener EstacionSismologica: " + e.getMessage());
        }
        return null;
    }
}
