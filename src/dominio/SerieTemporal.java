package dominio;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SerieTemporal {

    private int idSerie;
    private int idEvento;
    private boolean condicionAlarma;
    private double frecuenciaMuestreo;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraRegistro;
    private List<MuestraSismica> muestras = new ArrayList<>();

    // Constructor vacío
    public SerieTemporal() {}

    // Constructor completo
    public SerieTemporal(int idSerie, int idEvento, boolean condicionAlarma, double frecuenciaMuestreo,
                         LocalDateTime fechaHoraInicio, LocalDateTime fechaHoraRegistro) {
        this.idSerie = idSerie;
        this.idEvento = idEvento;
        this.condicionAlarma = condicionAlarma;
        this.frecuenciaMuestreo = frecuenciaMuestreo;
        this.fechaHoraInicio = fechaHoraInicio;
        this.fechaHoraRegistro = fechaHoraRegistro;
    }
    public static SerieTemporal obtenerPorId(int idSerie) {
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM SerieTemporal WHERE id_serie = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idSerie);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int idEvento = rs.getInt("id_evento");
                boolean condicion = rs.getInt("condicion_alarma") == 1;
                double frecuencia = rs.getDouble("frecuencia_muestreo");

                LocalDateTime inicio = parsearFecha(rs.getString("fecha_hora_inicio"));
                LocalDateTime registro = parsearFecha(rs.getString("fecha_hora_registro"));

                SerieTemporal serie = new SerieTemporal(idSerie, idEvento, condicion, frecuencia, inicio, registro);
                System.out.println("SerieTemporal cargada ID: " + idSerie);
                return serie;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener SerieTemporal: " + e.getMessage());
        }

        return null;
    }

    private static LocalDateTime parsearFecha(String fecha) {
        if (fecha == null) return null;
        return LocalDateTime.parse(fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    public List<MuestraSismica> obtenerMuestras() {
        List<MuestraSismica> lista = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT id_muestra FROM MuestraSismica WHERE id_serie = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idSerie);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idMuestra = rs.getInt("id_muestra");
                MuestraSismica muestra = MuestraSismica.obtenerPorId(idMuestra);
                lista.add(muestra);
            }

            System.out.println("Muestras cargadas para SerieTemporal " + idSerie + ": " + lista.size());

        } catch (SQLException e) {
            System.err.println("Error al obtener muestras: " + e.getMessage());
        }

        this.muestras = lista;
        return lista;
    }
    public void agregarMuestra(MuestraSismica muestra) {
        if (muestra != null) {
            muestras.add(muestra);
        }
    }

    public int getIdSerie() { return idSerie; }
    public int getIdEvento() { return idEvento; }
    public boolean isCondicionAlarma() { return condicionAlarma; }
    public double getFrecuenciaMuestreo() { return frecuenciaMuestreo; }
    public LocalDateTime getFechaHoraInicio() { return fechaHoraInicio; }
    public LocalDateTime getFechaHoraRegistro() { return fechaHoraRegistro; }
    public List<MuestraSismica> getMuestras() { return muestras; }

    public Sismografo buscarSismografoDeSerieTemporal() {
        String url = "jdbc:sqlite:src/resources/redsismica.db";

        // 1) Intentar si existe una asociación directa en la tabla SerieTemporal (campo id_sismografo)
        String sqlDirect = "SELECT id_sismografo FROM SerieTemporal WHERE id_serie = ?";
        // 2) Si no, buscar en MuestraSismica alguna muestra asociada que tenga id_sismografo
        String sqlFromMuestra = "SELECT id_sismografo FROM MuestraSismica WHERE id_serie = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement psDirect = conn.prepareStatement(sqlDirect)) {

            psDirect.setInt(1, this.idSerie);
            ResultSet rs = psDirect.executeQuery();
            if (rs.next()) {
                int idSismo = rs.getInt("id_sismografo");
                if (idSismo > 0) {
                    return Sismografo.obtenerPorId(idSismo);
                }
            }

            // si no hubo, intentar desde muestras
            try (PreparedStatement psM = conn.prepareStatement(sqlFromMuestra)) {
                psM.setInt(1, this.idSerie);
                ResultSet r2 = psM.executeQuery();
                if (r2.next()) {
                    int idSismo = r2.getInt("id_sismografo");
                    if (idSismo > 0) {
                        return Sismografo.obtenerPorId(idSismo);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error buscando sismógrafo para serie " + idSerie + ": " + e.getMessage());
        }
        return null;
    }
    public String buscarCodigoEstacion() {
        // 🔹 Si todavía no tenés estaciones reales, devolvemos una simulada
        // Podés mejorar esto después cuando existan estaciones en tu BD
        if (this.idSerie % 2 == 0) return "SJ01";   // San Juan
        else if (this.idSerie % 3 == 0) return "MDZ01"; // Mendoza
        else return "CBA01";  // Córdoba
    }
    public static List<SerieTemporal> obtenerPorEvento(int idEvento) {
        List<SerieTemporal> series = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM SerieTemporal WHERE id_evento = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEvento);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int idSerie = rs.getInt("id_serie");
                boolean condicion = rs.getInt("condicion_alarma") == 1;
                double frecuencia = rs.getDouble("frecuencia_muestreo");
                LocalDateTime inicio = parsearFecha(rs.getString("fecha_hora_inicio"));
                LocalDateTime registro = parsearFecha(rs.getString("fecha_hora_registro"));

                SerieTemporal serie = new SerieTemporal(idSerie, idEvento, condicion, frecuencia, inicio, registro);
                series.add(serie);
            }

            System.out.println("Series temporales encontradas para evento " + idEvento + ": " + series.size());

        } catch (SQLException e) {
            System.err.println("Error al obtener series temporales por evento: " + e.getMessage());
        }

        return series;
    }

}
