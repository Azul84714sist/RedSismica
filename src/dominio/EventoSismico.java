package dominio;

import estados.Estado;
// La clase cambioEstado se asume que está en 'estados' o donde sea necesario:
// import estados.cambioEstado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DEFINE LA CLASE
public class EventoSismico {

    // Declaración de atributos (incluyendo los que faltaban para evitar errores)
    private int id_evento;
    private String fechaHoraOcurrencia;
    private double latitudEpicentro;
    private double longitudEpicentro;
    private double latitudHipocentro;
    private double longitudHipocentro;
    private double valorMagnitud;
    private Estado estado; // 🟢 Tipo de atributo es Estado
    private AlcanceSismo alcance;
    private ClasificacionSismo clasificacion;
    private OrigenDeGeneracion origen;

    // Métodos (se asume que estas clases existen)
    private List<Object> datosSismicos;
    private List<Object> historialCambios; // Usamos Object para evitar el error de cambioEstado


    // --- Getters ---
    public int getIdEvento() { return id_evento; }
    public String getFechaHoraOcurrencia() { return fechaHoraOcurrencia; }
    public double getLatitudEpicentro() { return latitudEpicentro; }
    public double getLongitudEpicentro() { return longitudEpicentro; }
    public double getLatitudHipocentro() { return latitudHipocentro; }
    public double getLongitudHipocentro() { return longitudHipocentro; }
    public double getValorMagnitud() { return valorMagnitud; }

    // ✅ Devuelve el nombre delegado del objeto Estado
    public String getEstado() { return estado != null ? estado.getNombre() : "SIN ESTADO"; }

    public AlcanceSismo getAlcance() {return alcance;}
    public ClasificacionSismo getClasificacion() {return clasificacion;}
    public OrigenDeGeneracion getOrigen() {return origen;}

    // --- Constructor vacío ---
    public EventoSismico() {}

    // --- Metodo para verificar si un evento es autodetectado ---
    public boolean estaAutoDetectado() {
        // 🟢 Delega la lógica de filtrado al objeto Estado
        return estado != null && estado.esAutoDetectado();
    }

    // --- Metodo para obtener todos los eventos de la BD ---
    public static List<EventoSismico> obtenerTodos() {
        List<EventoSismico> lista = new ArrayList<>();
        String url = "jdbc:sqlite:src/resources/redsismica.db";
        String sql = "SELECT * FROM EventoSismico;";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                EventoSismico e = new EventoSismico();

                // Mapeo de datos
                e.id_evento = rs.getInt("id_evento");
                e.fechaHoraOcurrencia = rs.getString("fecha_hora_ocurrencia");
                e.latitudEpicentro = rs.getDouble("latitud_epicentro");
                e.longitudEpicentro = rs.getDouble("longitud_epicentro");
                e.latitudHipocentro = rs.getDouble("latitud_hipocentro");
                e.longitudHipocentro = rs.getDouble("longitud_hipocentro");
                e.valorMagnitud = rs.getDouble("valor_magnitud");

                final String estadoStr = rs.getString("estado"); // 🔴 Hacemos final para usar en la clase anónima

                // 🛑 CREACIÓN DE INSTANCIA USANDO CLASE ANÓNIMA
                e.estado = new Estado() {

                    @Override
                    public String getNombre() {
                        return estadoStr;
                    }

                    @Override
                    public boolean esAutoDetectado() {
                        // Lógica de estado incrustada, compara el String
                        return "autodetectado".equalsIgnoreCase(estadoStr);
                    }
                };

                lista.add(e);
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener eventos: " + ex.getMessage());
        }

        return lista;
    }

    // --- Método para filtrar solo los autodetectados (Usa el estaAutoDetectado delegado) ---
    public static List<EventoSismico> obtenerAutoDetectados() {
        List<EventoSismico> todos = obtenerTodos();
        List<EventoSismico> filtrados = new ArrayList<>();

        for (EventoSismico e : todos) {
            if (e.estaAutoDetectado()) {
                filtrados.add(e);
            }
        }
        return filtrados;
    }

    // --- Lógica de transición de estado (usa clases anónimas) ---

    // 🔴 Se crea una instancia anónima del estado "bloqueadoEnRevision"
    public void bloquearEventoSismico(int idAnalista) {
        Estado bloqueado = new Estado() {
            @Override
            public String getNombre() { return "bloqueadoEnRevision"; }
            @Override
            public boolean esAutoDetectado() { return false; }
        };
        cambiarEstado(bloqueado, idAnalista);
    }

    // 🔴 Recibe un objeto Estado
    private void cambiarEstado(Estado nuevoEstado, int idAnalista) {
        String estadoAnterior = obtenerEstadoActual(); // String de la BD

        // Usa getNombre() para el string que se guarda en la BD
        actualizarEstadoEnBD(nuevoEstado.getNombre());
        registrarCambioEstado(estadoAnterior, nuevoEstado.getNombre(), idAnalista);

        this.estado = nuevoEstado; // 🟢 actualiza en memoria con el objeto Estado
        System.out.println("Evento " + id_evento + " cambió de " + estadoAnterior + " a " + nuevoEstado.getNombre());
    }

    // --- Métodos de Persistencia (usan String) ---

    private String obtenerEstadoActual() {
        String sql = "SELECT estado FROM EventoSismico WHERE id_evento = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id_evento);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("estado"); // La BD devuelve un String
        } catch (SQLException e) {
            System.err.println("Error al obtener estado actual: " + e.getMessage());
        }
        return null;
    }

    private void registrarCambioEstado(String estadoAnterior, String estadoNuevo, int idAnalista) {
        String sqlInsert = "INSERT INTO CambioDeEstado (id_evento, estado_anterior, estado_nuevo, id_analista) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
            stmt.setInt(1, id_evento);
            stmt.setString(2, estadoAnterior);
            stmt.setString(3, estadoNuevo);
            stmt.setInt(4, idAnalista);
            stmt.executeUpdate();
            System.out.println("Cambio registrado: " + estadoAnterior + " → " + estadoNuevo);
        } catch (SQLException e) {
            System.err.println("Error al registrar cambio: " + e.getMessage());
        }
    }

    private void actualizarEstadoEnBD(String nuevoEstado) {
        String sql = "UPDATE EventoSismico SET estado = ?, fecha_revision = datetime('now') WHERE id_evento = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, id_evento);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
        }
    }

    // --- Métodos que no pudimos completar antes, pero son necesarios para que el compilador no marque error
    public void buscarDatosSismicos() {
        // Implementación incompleta para compilar.
        System.out.println("Búsqueda de datos sísmicos iniciada para evento " + id_evento);
    }

    public Object[] obtenerDatosDeEvento() {
        // ✅ Corrección: Usar 'new Object[]' seguido de llaves '{}'
        return new Object[] {
                fechaHoraOcurrencia,
                latitudEpicentro,
                longitudEpicentro,
                latitudHipocentro,
                longitudHipocentro,
                valorMagnitud
        };
    }
}