package dominio;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MuestraSismica {

    private int idMuestra;
    private int idSerie;
    private LocalDateTime fechaHora;
    private List<DetalleMuestra> detalles = new ArrayList<>();

    // Constructor vacío
    public MuestraSismica() {}

    // Constructor completo
    public MuestraSismica(int idMuestra, int idSerie, LocalDateTime fechaHora) {
        this.idMuestra = idMuestra;
        this.idSerie = idSerie;
        this.fechaHora = fechaHora;
    }

    // Getters
    public int getIdMuestra() { return idMuestra; }
    public int getIdSerie() { return idSerie; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public List<DetalleMuestra> getDetalles() { return detalles; }

    // ----------------------------------------------------
    // 1️⃣ Obtener una muestra específica por ID
    // ----------------------------------------------------
    public static MuestraSismica obtenerPorId(int idMuestra) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM MuestraSismica WHERE id_muestra = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMuestra);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int idSerie = rs.getInt("id_serie");
                String fechaStr = rs.getString("fecha_hora_muestra");
                LocalDateTime fecha = parsearFecha(fechaStr);

                MuestraSismica muestra = new MuestraSismica(idMuestra, idSerie, fecha);
                muestra.cargarDetallesMuestra(); // carga automáticamente sus detalles
                return muestra;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener muestra: " + e.getMessage());
        }

        return null;
    }

    // ----------------------------------------------------
    // 2️⃣ Cargar detalles de la muestra desde la base
    // ----------------------------------------------------
    public List<DetalleMuestra> cargarDetallesMuestra() {
        List<DetalleMuestra> lista = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT id_detalle FROM DetalleMuestraSismica WHERE id_muestra = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMuestra);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idDetalle = rs.getInt("id_detalle");
                DetalleMuestra detalle = DetalleMuestra.obtenerPorId(idDetalle);
                lista.add(detalle);
            }

            System.out.println("Detalles cargados para muestra " + idMuestra + ": " + lista.size());

        } catch (SQLException e) {
            System.err.println("Error al cargar detalles de muestra: " + e.getMessage());
        }

        this.detalles = lista;
        return lista;
    }

    // ----------------------------------------------------
    // 3️⃣ Obtener todas las muestras de una serie temporal
    // ----------------------------------------------------
    public static List<MuestraSismica> obtenerPorSerieTemporal(int idSerie) {
        List<MuestraSismica> lista = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM MuestraSismica WHERE id_serie = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idSerie);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idMuestra = rs.getInt("id_muestra");
                String fechaStr = rs.getString("fecha_hora_muestra");
                LocalDateTime fecha = parsearFecha(fechaStr);

                MuestraSismica muestra = new MuestraSismica(idMuestra, idSerie, fecha);
                muestra.cargarDetallesMuestra();
                lista.add(muestra);
            }

            System.out.println("Muestras obtenidas para serie " + idSerie + ": " + lista.size());

        } catch (SQLException e) {
            System.err.println("Error al obtener muestras por serie: " + e.getMessage());
        }

        return lista;
    }

    // ----------------------------------------------------
    // 🔧 Método auxiliar para parsear fechas
    // ----------------------------------------------------
    private static LocalDateTime parsearFecha(String fecha) {
        if (fecha == null) return null;
        return LocalDateTime.parse(fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
