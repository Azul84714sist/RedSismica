package dominio;

import java.sql.*;

public class TipoDato {

    private int idTipoDato;
    private String denominacion;
    private double valorUmbral;
    private String nombreUnidadMedida;

    // Constructor vacío
    public TipoDato() {}

    // Constructor completo
    public TipoDato(int idTipoDato, String denominacion, double valorUmbral, String nombreUnidadMedida) {
        this.idTipoDato = idTipoDato;
        this.denominacion = denominacion;
        this.valorUmbral = valorUmbral;
        this.nombreUnidadMedida = nombreUnidadMedida;
    }

    // Getters
    public int getIdTipoDato() { return idTipoDato; }
    public String getDenominacion() { return denominacion; }
    public double getValorUmbral() { return valorUmbral; }
    public String getNombreUnidadMedida() { return nombreUnidadMedida; }

    // ----------------------------------------------------
    // 1️⃣ Obtener un tipo de dato desde la BD
    // ----------------------------------------------------
    public static TipoDato obtenerPorId(int idTipoDato) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM TipoDato WHERE id_tipo_dato = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTipoDato);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String denominacion = rs.getString("denominacion");
                double valorUmbral = rs.getDouble("valor_umbral");
                String unidad = rs.getString("nombre_unidad_medida");

                TipoDato tipo = new TipoDato(idTipoDato, denominacion, valorUmbral, unidad);
                return tipo;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener tipo de dato: " + e.getMessage());
        }

        return null;
    }

    // ----------------------------------------------------
    // 2️⃣ Método getDatos(): devuelve info formateada
    // ----------------------------------------------------
    public String getDatos() {
        return "TipoDato{" +
                "id=" + idTipoDato +
                ", denominacion='" + denominacion + '\'' +
                ", unidad='" + nombreUnidadMedida + '\'' +
                ", umbral=" + valorUmbral +
                '}';
    }
}
