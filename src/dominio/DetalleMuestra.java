package dominio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleMuestra {

    private int idDetalle;
    private int idMuestra;
    private int idTipoDato;
    private double valor;
    private TipoDato tipoDato; // relación con TipoDato

    // Constructor vacío
    public DetalleMuestra() {}

    // Constructor completo
    public DetalleMuestra(int idDetalle, int idMuestra, int idTipoDato, double valor) {
        this.idDetalle = idDetalle;
        this.idMuestra = idMuestra;
        this.idTipoDato = idTipoDato;
        this.valor = valor;
    }

    // Getters
    public int getIdDetalle() { return idDetalle; }
    public int getIdMuestra() { return idMuestra; }
    public int getIdTipoDato() { return idTipoDato; }
    public double getValor() { return valor; }
    public TipoDato getTipoDato() { return tipoDato; }

    // ----------------------------------------------------
    // 1️⃣ Obtener un detalle por su ID
    // ----------------------------------------------------
    public static DetalleMuestra obtenerPorId(int idDetalle) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM DetalleMuestraSismica WHERE id_detalle = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idDetalle);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int idMuestra = rs.getInt("id_muestra");
                int idTipoDato = rs.getInt("id_tipo_dato");
                double valor = rs.getDouble("valor");

                DetalleMuestra detalle = new DetalleMuestra(idDetalle, idMuestra, idTipoDato, valor);

                // 🔹 Asociar el objeto TipoDato correspondiente
                detalle.tipoDato = TipoDato.obtenerPorId(idTipoDato);

                return detalle;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener detalle: " + e.getMessage());
        }

        return null;
    }

    // ----------------------------------------------------
    // 2️⃣ Obtener todos los detalles de una muestra
    // ----------------------------------------------------
    public static List<DetalleMuestra> obtenerPorMuestraSismicaId(int idMuestra) {
        List<DetalleMuestra> lista = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM DetalleMuestraSismica WHERE id_muestra = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMuestra);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idDetalle = rs.getInt("id_detalle");
                int idTipoDato = rs.getInt("id_tipo_dato");
                double valor = rs.getDouble("valor");

                DetalleMuestra detalle = new DetalleMuestra(idDetalle, idMuestra, idTipoDato, valor);
                detalle.tipoDato = TipoDato.obtenerPorId(idTipoDato);
                lista.add(detalle);
            }

            System.out.println("Detalles obtenidos para muestra " + idMuestra + ": " + lista.size());

        } catch (SQLException e) {
            System.err.println("Error al obtener detalles por muestra: " + e.getMessage());
        }

        return lista;
    }
}
