package dominio;
import estados.cambioEstado;
import java.sql.*; //Importa todas las clases del paquete java.sql necesarias para trabajar con bases de datos SQL en Java
import java.util.ArrayList; //Importa la clase ArrayList, utilizada para crear listas dinámicas de eventos.
import java.util.List; //Importa la interfaz List, que se utiliza para definir el tipo de dato que devuelven los métodos de consulta.

//DEFINE LA CLASE
public class EventoSismico {

    //Declaración de atributos
    private int id_evento;
    private String fechaHoraOcurrencia;
    private double latitudEpicentro;
    private double longitudEpicentro;
    private double latitudHipocentro;
    private double longitudHipocentro;
    private double valorMagnitud;
    private String estado;
    private AlcanceSismo alcance;
    private ClasificacionSismo clasificacion;
    private OrigenDeGeneracion origen;


    // --- Getters --- Métodos "Getter". Permiten acceder y obtener el valor de los atributos privados de la
    // clase desde fuera de ella (encapsulamiento).
    //SE VEN RAROS XQ ESTAN EN UNA SOLA LINEA PARA AHORRAR ESPACIO
    public int getIdEvento() { return id_evento; }
    public String getFechaHoraOcurrencia() { return fechaHoraOcurrencia; }
    public double getLatitudEpicentro() { return latitudEpicentro; }
    public double getLongitudEpicentro() { return longitudEpicentro; }
    public double getLatitudHipocentro() { return latitudHipocentro; }
    public double getLongitudHipocentro() { return longitudHipocentro; }
    public double getValorMagnitud() { return valorMagnitud; }
    public String getEstado() { return estado; }

    public AlcanceSismo getAlcance() {return alcance;}

    public ClasificacionSismo getClasificacion() {return clasificacion;}

    public OrigenDeGeneracion getOrigen() {return origen;}

    // --- Constructor vacío ---
    public EventoSismico() {}

    // --- Metodo para verificar si un evento es autodetectado --- deberia devolver un booleano
    public boolean estaAutoDetectado() {
        return "autoDetectado".equalsIgnoreCase(estado);
        //Devuelve true si el atributo estado es igual a "autoDetectado",
        // ignorando si está en mayúsculas o minúsculas.
    }

    // --- Metodo para obtener todos los eventos de la BD ---
    //este metodo ya sabemos que retornara una lista de eventos sismicos
    public static List<EventoSismico> obtenerTodos() {
        List<EventoSismico> lista = new ArrayList<>(); //Inicializa la lista que se llenará con los eventos recuperados de la base de datos.
        String url = "jdbc:sqlite:src/resources/redsismica.db"; //Define la URL de conexión a la BD SQLite, apuntando al archivo en la carpeta src/resources.
        String sql = "SELECT * FROM EventoSismico;"; //Define la consulta SQL para seleccionar todos los campos (*) de la tabla EventoSismico.

        try (Connection conn = DriverManager.getConnection(url); //Intenta establecer la conexión con la BD usando la URL. Usa try-with-resources para asegurar que la conexión se cierre automáticamente.
             PreparedStatement stmt = conn.prepareStatement(sql); // Prepara la sentencia SQL a ejecutar. PreparedStatement es más eficiente y seguro que Statement
             ResultSet rs = stmt.executeQuery()) { //Ejecuta la consulta (SELECT) y almacena los resultados en el objeto ResultSet (rs).

            while (rs.next()) { //Itera sobre cada fila (registro de evento) devuelta por la consulta en el ResultSet.
                EventoSismico e = new EventoSismico(); //Crea una nueva instancia u objeto vacía de EventoSismico para almacenar los datos de la fila actual.
                //Mapeo de datos. Asigna los valores recuperados de la columna de la BD (ej. rs.getInt("id_evento")) a los atributos del objeto e.
                e.id_evento = rs.getInt("id_evento");
                e.fechaHoraOcurrencia = rs.getString("fecha_hora_ocurrencia");
                e.latitudEpicentro = rs.getDouble("latitud_epicentro");
                e.longitudEpicentro = rs.getDouble("longitud_epicentro");
                e.latitudHipocentro = rs.getDouble("latitud_hipocentro");
                e.longitudHipocentro = rs.getDouble("longitud_hipocentro");
                e.valorMagnitud = rs.getDouble("valor_magnitud");
                e.estado = rs.getString("estado");
                lista.add(e); //Agrega el objeto EventoSismico completamente cargado a la lista.
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener eventos: " + ex.getMessage());
        }

        return lista;
    }

    // --- Método para filtrar solo los autodetectados ---
    public static List<EventoSismico> obtenerAutoDetectados() {
        List<EventoSismico> todos = obtenerTodos(); //Llama al metodo anterior para obtener la lista completa de eventos de la BD.
        List<EventoSismico> filtrados = new ArrayList<>(); // Inicializa una nueva lista que solo contendrá los eventos que cumplan el criterio de filtro.

        for (EventoSismico e : todos) {
            if (e.estaAutoDetectado()) {
                filtrados.add(e);
            }
        }

        return filtrados; // Devuelve la lista final de eventos filtrados.
    }
    private List<cambioEstado> historialCambios = new ArrayList<>();

    public void bloquearEventoSismico(int idAnalista) {
        cambiarEstado("bloqueadoEnRevision", idAnalista);
    }

    private void cambiarEstado(String nuevoEstado, int idAnalista) {
        String estadoAnterior = obtenerEstadoActual();

        actualizarEstadoEnBD(nuevoEstado);
        registrarCambioEstado(estadoAnterior, nuevoEstado, idAnalista);

        this.estado = nuevoEstado; // actualiza también en memoria
        System.out.println("Evento " + id_evento + " cambió de " + estadoAnterior + " a " + nuevoEstado);
    }

    private String obtenerEstadoActual() {
        String sql = "SELECT estado FROM EventoSismico WHERE id_evento = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/resources/redsismica.db");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id_evento);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("estado");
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

    public void buscarDatosSismicos() {
        String url = "jdbc:sqlite:src/resources/redsismica.db";

        try (Connection conn = DriverManager.getConnection(url)) {

            // 1️⃣ Obtener series temporales asociadas
            String sqlSeries = "SELECT id_serie FROM SerieTemporal WHERE id_evento = ?";
            try (PreparedStatement stmtSeries = conn.prepareStatement(sqlSeries)) {
                stmtSeries.setInt(1, id_evento);
                ResultSet rsSeries = stmtSeries.executeQuery();

                while (rsSeries.next()) {
                    int idSerie = rsSeries.getInt("id_serie");
                    SerieTemporal serie = SerieTemporal.obtenerPorId(idSerie);
                    if (serie == null) {
                        System.err.println("SerieTemporal nula para id: " + idSerie);
                        continue;
                    }

                    // 2️⃣ Obtener muestras asociadas
                    List<MuestraSismica> muestras = serie.obtenerMuestras();
                    if (muestras == null || muestras.isEmpty()) {
                        System.out.println("No hay muestras para la serie " + idSerie);
                    } else {
                        // 🔹 Recorremos una copia para evitar ConcurrentModificationException
                        for (MuestraSismica muestra : new ArrayList<>(muestras)) {
                            if (muestra == null) continue;

                            System.out.println("  Muestra ID: " + muestra.getIdMuestra() +
                                    " | Fecha: " + muestra.getFechaHora());

                            // 3️⃣ Obtener detalles de cada muestra
                            List<DetalleMuestra> detalles = muestra.getDetalles();
                            if (detalles == null || detalles.isEmpty()) {
                                System.out.println("    Sin detalles para muestra " + muestra.getIdMuestra());
                                continue;
                            }

                            for (DetalleMuestra detalle : detalles) {
                                if (detalle == null) continue;

                                // 4️⃣ Obtener tipo de dato y sus atributos
                                TipoDato tipo = TipoDato.obtenerPorId(detalle.getIdTipoDato());
                                if (tipo == null) {
                                    System.err.println("TipoDato nulo para id: " + detalle.getIdTipoDato());
                                    continue;
                                }

                                System.out.println("    - Dato: " + tipo.getDenominacion() +
                                        " | Valor: " + detalle.getValor() +
                                        " " + tipo.getNombreUnidadMedida() +
                                        " | Umbral: " + tipo.getValorUmbral());
                            }

                            // 5️⃣ Agregar la muestra procesada a la serie
                            serie.agregarMuestra(muestra);
                        }
                    }

                    // 6️⃣ Buscar código de estación asociado a la serie
                    Sismografo sismo = serie.buscarSismografoDeSerieTemporal();
                    if (sismo != null) {
                        EstacionSismologica estacion = sismo.obtenerEstacion();
                        if (estacion != null) {
                            System.out.println("Serie temporal " + idSerie +
                                    " corresponde a estación: " + estacion.getCodigoEstacion());
                        } else {
                            System.out.println("Serie temporal " + idSerie +
                                    " tiene sismógrafo pero sin estación asociada.");
                        }
                    } else {
                        System.out.println("No se encontró sismógrafo asociado a la serie " + idSerie);
                    }
                }
            }

            System.out.println("✅ Datos sísmicos completamente cargados para el evento " + id_evento);

        } catch (SQLException e) {
            System.err.println("Error al buscar datos sísmicos: " + e.getMessage());
        }
    }





}
