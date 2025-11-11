package ui;

import dominio.EventoSismico;
import gestores.Gestor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class VentanaEventos extends JFrame {

    private JTable tablaEventos;
    private JButton btnSeleccionar;
    private DefaultTableModel modelo;
    private List<EventoSismico> listaEventos; // guardamos los objetos reales

    public VentanaEventos() {
        setTitle("Eventos Sísmicos Detectados");
        setSize(900, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
        cargarEventosAutodetectados();
    }

    private void inicializarComponentes() {
        String[] columnas = {
                "Fecha/Hora",
                "Magnitud",
                "Latitud Epicentro",
                "Longitud Epicentro",
                "Latitud Hipocentro",
                "Longitud Hipocentro",
                "Estado"
        };

        modelo = new DefaultTableModel(columnas, 0);
        tablaEventos = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tablaEventos);

        // 🔹 Botón para seleccionar un evento
        btnSeleccionar = new JButton("Seleccionar Evento");

        // Panel inferior con un solo botón
        JPanel panelInferior = new JPanel();
        panelInferior.add(btnSeleccionar);

        add(scroll, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // --- Doble clic en una fila ---
        tablaEventos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablaEventos.getSelectedRow() != -1) {
                    seleccionarEvento();
                }
            }
        });

        // --- Clic en botón Seleccionar ---
        btnSeleccionar.addActionListener(e -> seleccionarEvento());
    }

    private void cargarEventosAutodetectados() {
        modelo.setRowCount(0);

        // ✅ Obtenemos los eventos autodetectados desde la base
        List<EventoSismico> eventos = EventoSismico.obtenerAutoDetectados();

        // ✅ Creamos el gestor y los ordenamos
        Gestor gestor = new Gestor();
        listaEventos = gestor.ordenarEventosSismicos(eventos);

        // ✅ Mostramos en la tabla
        for (EventoSismico e : listaEventos) {
            Object[] fila = {
                    e.getFechaHoraOcurrencia(),
                    e.getValorMagnitud(),
                    e.getLatitudEpicentro(),
                    e.getLongitudEpicentro(),
                    e.getLatitudHipocentro(),
                    e.getLongitudHipocentro(),
                    e.getEstado()
            };
            modelo.addRow(fila);
        }
    }

    // 🔹 Maneja la selección del evento
    private void seleccionarEvento() {
        int filaSeleccionada = tablaEventos.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccioná un evento.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EventoSismico eventoSeleccionado = listaEventos.get(filaSeleccionada);

        // ✅ Procesar el cambio de estado
        Gestor gestor = new Gestor();
        gestor.procesarSeleccion(eventoSeleccionado, 1); // ejemplo: analista logueado = 1

        // ✅ Mostrar detalles en nueva ventana
        VentanaDetalleEvento detalle = new VentanaDetalleEvento(eventoSeleccionado);
        detalle.setVisible(true);
    }

}
