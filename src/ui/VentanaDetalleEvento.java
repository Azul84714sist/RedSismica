package ui;

import dominio.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaDetalleEvento extends JFrame {

    private EventoSismico evento;

    public VentanaDetalleEvento(EventoSismico evento) {
        this.evento = evento;

        setTitle("Detalle del Evento Sísmico #" + evento.getIdEvento());
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarInterfaz();
    }

    private void inicializarInterfaz() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // -------- PANEL SUPERIOR: INFO GENERAL --------
        JTextArea areaInfo = new JTextArea();
        areaInfo.setEditable(false);
        areaInfo.setFont(new Font("Consolas", Font.PLAIN, 14));

        // 🔹 Buscar y cargar datos del evento
        evento.buscarDatosSismicos();

        String texto =
                "📍 Evento Sísmico #" + evento.getIdEvento() + "\n" +
                        "Fecha/Hora: " + evento.getFechaHoraOcurrencia() + "\n" +
                        "Magnitud: " + evento.getValorMagnitud() + "\n" +
                        "Latitud epicentro: " + evento.getLatitudEpicentro() + "\n" +
                        "Longitud epicentro: " + evento.getLongitudEpicentro() + "\n" +
                        "\n--- Clasificación del Evento ---\n" +
                        "Alcance: " + (evento.getAlcance() != null ? evento.getAlcance().getNombre() : "N/D") + "\n" +
                        "Clasificación: " + (evento.getClasificacion() != null ? evento.getClasificacion().getNombre() : "N/D") + "\n" +
                        "Origen: " + (evento.getOrigen() != null ? evento.getOrigen().getNombre() : "N/D") + "\n";

        areaInfo.setText(texto);
        panelPrincipal.add(new JScrollPane(areaInfo), BorderLayout.NORTH);

        // -------- PANEL CENTRAL: DATOS DE SERIES TEMPORALES --------
        DefaultTableModel modeloTabla = new DefaultTableModel();
        modeloTabla.setColumnIdentifiers(new String[]{
                "Estación", "Fecha Muestra", "Tipo de Dato", "Valor", "Unidad", "Umbral"
        });

        JTable tabla = new JTable(modeloTabla);
        JScrollPane scroll = new JScrollPane(tabla);

        // 🔹 Simulamos obtener las series y sus muestras
        List<SerieTemporal> series = SerieTemporal.obtenerPorEvento(evento.getIdEvento());

        for (SerieTemporal serie : series) {
            String estacion = serie.buscarCodigoEstacion();

            List<MuestraSismica> muestras = serie.obtenerMuestras();
            for (MuestraSismica muestra : muestras) {
                List<DetalleMuestra> detalles = muestra.cargarDetallesMuestra();

                for (DetalleMuestra detalle : detalles) {
                    TipoDato tipo = detalle.getTipoDato();
                    modeloTabla.addRow(new Object[]{
                            estacion,
                            muestra.getFechaHora(),
                            tipo.getDenominacion(),
                            detalle.getValor(),
                            tipo.getNombreUnidadMedida(),
                            tipo.getValorUmbral()
                    });
                }
            }
        }

        panelPrincipal.add(scroll, BorderLayout.CENTER);

        // -------- PANEL INFERIOR: IMÁGENES DE SISMOGRAMAS --------
        JPanel panelImagenes = new JPanel();
        panelImagenes.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelImagenes.setBorder(BorderFactory.createTitledBorder("Sismogramas por Estación"));

// 🔹 Recorremos las estaciones únicas de las series
        java.util.Set<String> estacionesMostradas = new java.util.HashSet<>();

        for (SerieTemporal serie : series) {
            String codigoEstacion = serie.buscarCodigoEstacion();

            // Evita repetir imágenes si varias series pertenecen a la misma estación
            if (!estacionesMostradas.add(codigoEstacion)) continue;

            String rutaImagen = "/resources/sismogramas/" + codigoEstacion.toLowerCase() + ".png";
            ImageIcon icono = null;
            try {
                icono = new ImageIcon(getClass().getResource(rutaImagen));
            } catch (Exception e) {
                // Si no existe, usar imagen por defecto
                icono = new ImageIcon(getClass().getResource("/resources/sismogramas/default.png"));
            }

            // Escalamos para que no sean gigantes
            Image img = icono.getImage().getScaledInstance(250, 150, Image.SCALE_SMOOTH);
            JLabel lbl = new JLabel(new ImageIcon(img));
            lbl.setText(codigoEstacion);
            lbl.setHorizontalTextPosition(JLabel.CENTER);
            lbl.setVerticalTextPosition(JLabel.BOTTOM);
            lbl.setFont(new Font("Consolas", Font.BOLD, 13));
            panelImagenes.add(lbl);
        }

// Agregamos el panel inferior
        panelPrincipal.add(panelImagenes, BorderLayout.SOUTH);


        add(panelPrincipal);
    }
}
