package dominio;

import java.sql.*;

public class Sismografo {
    private int idSismografo;
    private String nroSerie;
    private String modelo;
    private String fabricante;
    private Integer idEstacion; // puede ser null
    private EstacionSismologica estacionCache;

    public Sismografo(int idSismografo, String nroSerie, String modelo, String fabricante, Integer idEstacion) {
        this.idSismografo = idSismografo;
        this.nroSerie = nroSerie;
        this.modelo = modelo;
        this.fabricante = fabricante;
        this.idEstacion = idEstacion;
    }

    public int getIdSismografo() { return idSismografo; }
    public String getNroSerie() { return nroSerie; }
    public String getModelo() { return modelo; }
    public String getFabricante() { return fabricante; }

    public EstacionSismologica obtenerEstacion() {
        if (estacionCache != null) return estacionCache;
        if (idEstacion == null) return null;
        estacionCache = EstacionSismologica.obtenerPorId(idEstacion);
        return estacionCache;
    }

    public static Sismografo obtenerPorId(int id) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT id_sismografo, nro_serie, modelo, fabricante, id_estacion FROM Sismografo WHERE id_sismografo = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int idS = rs.getInt("id_sismografo");
                String nro = rs.getString("nro_serie");
                String mod = rs.getString("modelo");
                String fab = rs.getString("fabricante");
                int idEst = rs.getInt("id_estacion");
                Integer idEstObj = rs.wasNull() ? null : idEst;
                return new Sismografo(idS, nro, mod, fab, idEstObj);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener Sismografo: " + e.getMessage());
        }
        return null;
    }
}
