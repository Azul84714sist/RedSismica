package resources;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseInitializer {

    private static final String DB_URL = "jdbc:sqlite:src/resources/redsismica.db";

    public static void initialize() {

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: Librería SQLite JDBC no encontrada.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            System.out.println("--- Conexión exitosa a DB: " + DB_URL);

            // ----------------------------------------------------
            // 1. TABLAS PRINCIPALES
            // ----------------------------------------------------

            // Tabla AlcanceSismo
            String sql_alcance = "CREATE TABLE IF NOT EXISTS AlcanceSismo (" +
                    "id_alcance INTEGER PRIMARY KEY," +
                    "nombre TEXT NOT NULL," +
                    "descripcion TEXT" +
                    ");";
            stmt.execute(sql_alcance);

            // Tabla ClasificacionSismo
            String sql_clasificacion = "CREATE TABLE IF NOT EXISTS ClasificacionSismo (" +
                    "id_clasificacion INTEGER PRIMARY KEY," +
                    "nombre TEXT NOT NULL," +
                    "kmProfundidadDesde REAL," +
                    "kmProfundidadHasta REAL" +
                    ");";
            stmt.execute(sql_clasificacion);

            // Tabla OrigenDeGeneracion
            String sql_origen = "CREATE TABLE IF NOT EXISTS OrigenDeGeneracion (" +
                    "id_origen INTEGER PRIMARY KEY," +
                    "nombre TEXT NOT NULL," +
                    "descripcion TEXT" +
                    ");";
            stmt.execute(sql_origen);

            // Tabla MagnitudRichter
            String sql_magnitud = "CREATE TABLE IF NOT EXISTS MagnitudRichter (" +
                    "id_magnitud INTEGER PRIMARY KEY," +
                    "nombre TEXT NOT NULL," +
                    "descripcion TEXT" +
                    ");";
            stmt.execute(sql_magnitud);

            // EventoSismico
            String sql_evento = "CREATE TABLE IF NOT EXISTS EventoSismico (" +
                    "id_evento INTEGER PRIMARY KEY," +
                    "fecha_hora_ocurrencia TEXT NOT NULL," +
                    "latitud_epicentro REAL," +
                    "longitud_epicentro REAL," +
                    "latitud_hipocentro REAL," +
                    "longitud_hipocentro REAL," +
                    "valor_magnitud REAL," +
                    "id_alcance INTEGER," +
                    "id_clasificacion INTEGER," +
                    "id_origen INTEGER," +
                    "id_magnitud INTEGER," +
                    "estado TEXT," +
                    "fecha_revision TEXT," +
                    "responsable_revision TEXT," +
                    "FOREIGN KEY (id_alcance) REFERENCES AlcanceSismo(id_alcance)," +
                    "FOREIGN KEY (id_clasificacion) REFERENCES ClasificacionSismo(id_clasificacion)," +
                    "FOREIGN KEY (id_origen) REFERENCES OrigenDeGeneracion(id_origen)," +
                    "FOREIGN KEY (id_magnitud) REFERENCES MagnitudRichter(id_magnitud)" +
                    ");";
            stmt.execute(sql_evento);

            // TipoDato
            String sql_tipo_dato = "CREATE TABLE IF NOT EXISTS TipoDato (" +
                    "id_tipo_dato INTEGER PRIMARY KEY," +
                    "denominacion TEXT NOT NULL," +
                    "valor_umbral REAL," +
                    "nombre_unidad_medida TEXT" +
                    ");";
            stmt.execute(sql_tipo_dato);

            // SerieTemporal
            String sql_serie = "CREATE TABLE IF NOT EXISTS SerieTemporal (" +
                    "id_serie INTEGER PRIMARY KEY," +
                    "id_evento INTEGER NOT NULL," +
                    "condicion_alarma INTEGER," +
                    "frecuencia_muestreo REAL," +
                    "fecha_hora_inicio TEXT," +
                    "fecha_hora_registro TEXT," +
                    "FOREIGN KEY (id_evento) REFERENCES EventoSismico(id_evento)" +
                    ");";
            stmt.execute(sql_serie);

            // MuestraSismica
            String sql_muestra = "CREATE TABLE IF NOT EXISTS MuestraSismica (" +
                    "id_muestra INTEGER PRIMARY KEY," +
                    "id_serie INTEGER NOT NULL," +
                    "fecha_hora_muestra TEXT NOT NULL," +
                    "FOREIGN KEY (id_serie) REFERENCES SerieTemporal(id_serie)" +
                    ");";
            stmt.execute(sql_muestra);

            // DetalleMuestraSismica
            String sql_detalle = "CREATE TABLE IF NOT EXISTS DetalleMuestraSismica (" +
                    "id_detalle INTEGER PRIMARY KEY," +
                    "id_muestra INTEGER NOT NULL," +
                    "id_tipo_dato INTEGER NOT NULL," +
                    "valor REAL," +
                    "FOREIGN KEY (id_muestra) REFERENCES MuestraSismica(id_muestra)," +
                    "FOREIGN KEY (id_tipo_dato) REFERENCES TipoDato(id_tipo_dato)" +
                    ");";
            stmt.execute(sql_detalle);

            // CambioDeEstado
            String sql_cambio_estado = "CREATE TABLE IF NOT EXISTS CambioDeEstado (" +
                    "id_cambio INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "id_evento INTEGER NOT NULL," +
                    "estado_anterior TEXT," +
                    "estado_nuevo TEXT NOT NULL," +
                    "fecha_hora_cambio TEXT DEFAULT (datetime('now'))," +
                    "id_analista INTEGER," +
                    "FOREIGN KEY (id_evento) REFERENCES EventoSismico(id_evento)" +
                    ");";

            stmt.execute(sql_cambio_estado);
            // Tabla EstacionSismologica
            String sql_estacion = "CREATE TABLE IF NOT EXISTS EstacionSismologica (" +
                    "id_estacion INTEGER PRIMARY KEY," +
                    "codigo_estacion TEXT NOT NULL," +
                    "nombre TEXT" +
                    ");";
            stmt.execute(sql_estacion);

            // Tabla Sismografo
            String sql_sismografo = "CREATE TABLE IF NOT EXISTS Sismografo (" +
                    "id_sismografo INTEGER PRIMARY KEY," +
                    "nro_serie TEXT," +
                    "modelo TEXT," +
                    "fabricante TEXT," +
                    "id_estacion INTEGER," +
                    "FOREIGN KEY (id_estacion) REFERENCES EstacionSismologica(id_estacion)" +
                    ");";
            stmt.execute(sql_sismografo);

            // Relacionar SerieTemporal con Sismografo
            stmt.execute("ALTER TABLE SerieTemporal ADD COLUMN id_sismografo INTEGER;");
            // Tabla Empleado
            String sql_empleado = "CREATE TABLE IF NOT EXISTS Empleado (" +
                    "id_empleado INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nombre TEXT NOT NULL," +
                    "descripcion TEXT" +
                    ");";
            stmt.execute(sql_empleado);

            // Tabla Usuario
            String sql_usuario = "CREATE TABLE IF NOT EXISTS Usuario (" +
                    "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nombre_usuario TEXT NOT NULL UNIQUE," +
                    "contrasenia TEXT NOT NULL," +
                    "id_empleado INTEGER NOT NULL," +
                    "FOREIGN KEY (id_empleado) REFERENCES Empleado(id_empleado)" +
                    ");";
            stmt.execute(sql_usuario);

            // Tabla Sesion
            String sql_sesion = "CREATE TABLE IF NOT EXISTS Sesion (" +
                    "id_sesion INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "fecha_hora_inicio TEXT DEFAULT (datetime('now'))," +
                    "fecha_hora_fin TEXT," +
                    "id_usuario INTEGER NOT NULL," +
                    "FOREIGN KEY (id_usuario) REFERENCES Usuario(id_usuario)" +
                    ");";
            stmt.execute(sql_sesion);


            System.out.println("Estructura de la base de datos creada con éxito.");

            // ----------------------------------------------------
            // 2. DATOS DE EJEMPLO
            // ----------------------------------------------------

            // Alcances
            stmt.executeUpdate("INSERT OR IGNORE INTO AlcanceSismo VALUES (1, 'Menor', 'Sismo leve');");
            stmt.executeUpdate("INSERT OR IGNORE INTO AlcanceSismo VALUES (2, 'Moderado', 'Sismo perceptible');");
            stmt.executeUpdate("INSERT OR IGNORE INTO AlcanceSismo VALUES (3, 'Mayor', 'Sismo de gran intensidad');");

            // Clasificaciones
            stmt.executeUpdate("INSERT OR IGNORE INTO ClasificacionSismo VALUES (1, 'Superficial', 0, 70);");
            stmt.executeUpdate("INSERT OR IGNORE INTO ClasificacionSismo VALUES (2, 'Intermedio', 70, 300);");
            stmt.executeUpdate("INSERT OR IGNORE INTO ClasificacionSismo VALUES (3, 'Profundo', 300, 700);");

            // Orígenes
            stmt.executeUpdate("INSERT OR IGNORE INTO OrigenDeGeneracion VALUES (1, 'Tectónico', 'Movimiento de placas');");
            stmt.executeUpdate("INSERT OR IGNORE INTO OrigenDeGeneracion VALUES (2, 'Volcánico', 'Actividad volcánica');");
            stmt.executeUpdate("INSERT OR IGNORE INTO OrigenDeGeneracion VALUES (3, 'Artificial', 'Causado por el hombre');");

            // Magnitudes
            stmt.executeUpdate("INSERT OR IGNORE INTO MagnitudRichter VALUES (1, 'Menor a 3.0', 'Sismo no perceptible');");
            stmt.executeUpdate("INSERT OR IGNORE INTO MagnitudRichter VALUES (2, '3.0 - 5.9', 'Sismo perceptible');");
            stmt.executeUpdate("INSERT OR IGNORE INTO MagnitudRichter VALUES (3, '6.0 o más', 'Sismo destructivo');");

            // Tipos de datos
            stmt.executeUpdate("INSERT OR IGNORE INTO TipoDato VALUES (1, 'Velocidad de Onda', 0.5, 'm/s');");
            stmt.executeUpdate("INSERT OR IGNORE INTO TipoDato VALUES (2, 'Frecuencia de Onda', 10.0, 'Hz');");

            stmt.executeUpdate("INSERT OR IGNORE INTO EstacionSismologica VALUES (1, 'SJ01', 'Estación San Juan');");
            stmt.executeUpdate("INSERT OR IGNORE INTO Sismografo VALUES (1, 'SR1001', 'X-200', 'GeoTech', 1);");
            stmt.executeUpdate("UPDATE SerieTemporal SET id_sismografo = 1 WHERE id_serie = 1;");

            // SerieTemporal de prueba
            stmt.executeUpdate("INSERT OR IGNORE INTO SerieTemporal VALUES (1, 101, 0, 20.0, '2025-05-15 14:00:00', '2025-05-15 14:05:00', 1);");
            stmt.executeUpdate("INSERT OR IGNORE INTO SerieTemporal VALUES (2, 102, 1, 10.0, '2025-05-16 08:30:00', '2025-05-16 08:45:00', 1);");

            // ----------------------------------------------------
            // 3. MUESTRAS DE PRUEBA
            // ----------------------------------------------------

            // Muestras para SerieTemporal 1
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (1, 1, '2025-05-15 14:01:00');");
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (2, 1, '2025-05-15 14:02:00');");

            // Muestras para SerieTemporal 2
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (3, 2, '2025-05-16 08:31:00');");
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (4, 2, '2025-05-16 08:32:00');");

            // Detalles de las muestras (tipo de dato, valor)
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (1, 1, 1, 0.45);"); // Velocidad de onda
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (2, 1, 2, 12.3);"); // Frecuencia
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (3, 2, 1, 0.52);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (4, 2, 2, 11.8);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (5, 3, 1, 0.47);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (6, 3, 2, 10.9);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (7, 4, 1, 0.50);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (8, 4, 2, 11.5);");

            // Empleados
            stmt.executeUpdate("INSERT OR IGNORE INTO Empleado VALUES (1, 'Analista Juan Pérez', 'Analista en Sismos');");
            stmt.executeUpdate("INSERT OR IGNORE INTO Empleado VALUES (2, 'Supervisora Laura Gómez', 'Analista Experta');");

            // Usuarios
            stmt.executeUpdate("INSERT OR IGNORE INTO Usuario VALUES (1, 'juanperez', '1234', 1);");
            stmt.executeUpdate("INSERT OR IGNORE INTO Usuario VALUES (2, 'lauragomez', 'abcd', 2);");

            // ✅ Correcto
            stmt.executeUpdate("INSERT OR IGNORE INTO Sesion VALUES (1, datetime('now', '-10 minutes'), NULL, 1);");

                    // ----------------------------------------------------
            // 4. EVENTOS DE PRUEBA
            // ----------------------------------------------------

            stmt.executeUpdate("INSERT OR IGNORE INTO EventoSismico " +
                    "(id_evento, fecha_hora_ocurrencia, latitud_epicentro, longitud_epicentro, latitud_hipocentro, longitud_hipocentro, valor_magnitud, id_alcance, id_clasificacion, id_origen, id_magnitud, estado) " +
                    "VALUES (101, '2025-05-15 14:00:00', -33.4, -70.6, -33.6, -70.5, 6.8, 3, 2, 1, 3, 'confirmado');");

            stmt.executeUpdate("INSERT OR IGNORE INTO EventoSismico " +
                    "(id_evento, fecha_hora_ocurrencia, latitud_epicentro, longitud_epicentro, latitud_hipocentro, longitud_hipocentro, valor_magnitud, id_alcance, id_clasificacion, id_origen, id_magnitud, estado) " +
                    "VALUES (102, '2025-05-16 08:30:00', -30.1, -69.2, -30.3, -69.0, 5.1, 2, 1, 1, 2, 'autoDetectado');");

            stmt.executeUpdate("INSERT OR IGNORE INTO EventoSismico " +
                    "(id_evento, fecha_hora_ocurrencia, latitud_epicentro, longitud_epicentro, latitud_hipocentro, longitud_hipocentro, valor_magnitud, id_alcance, id_clasificacion, id_origen, id_magnitud, estado) " +
                    "VALUES (103, '2025-05-16 11:45:00', -35.8, -71.5, -35.9, -71.4, 4.3, 1, 1, 2, 2, 'autoDetectado');");

            // SerieTemporal para evento 103
            stmt.executeUpdate("INSERT OR IGNORE INTO SerieTemporal VALUES (3, 103, 0, 15.0, '2025-05-16 11:45:00', '2025-05-16 12:00:00',1);");

        // Muestras de prueba para la serie 3
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (5, 3, '2025-05-16 11:46:00');");
            stmt.executeUpdate("INSERT OR IGNORE INTO MuestraSismica VALUES (6, 3, '2025-05-16 11:47:00');");

        // Detalles de las muestras
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (9, 5, 1, 0.48);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (10, 5, 2, 12.1);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (11, 6, 1, 0.52);");
            stmt.executeUpdate("INSERT OR IGNORE INTO DetalleMuestraSismica VALUES (12, 6, 2, 11.9);");

        // Asociar la serie 3 al mismo sismógrafo (opcional)
            stmt.executeUpdate("UPDATE SerieTemporal SET id_sismografo = 1 WHERE id_serie = 3;");


            System.out.println("Datos iniciales cargados correctamente.");

        } catch (Exception e) {
            System.err.println("Fallo durante la inicialización de la DB: " + e.getMessage());
        }
    }
}
