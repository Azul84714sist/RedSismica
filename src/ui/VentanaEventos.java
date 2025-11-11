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
    private List<EventoSismico> listaEventos;

    public VentanaEventos() {
        setTitle("Eventos Sísmicos Detectados");
        setSize(900, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 🛑 Importante: Eliminamos la llamada a cargarEventosAutodetectados() de aquí.
        inicializarComponentes();
    }

    // 🔹 1. Método público llamado desde la ventana principal
    public void opcRegistrarResultadoDeRevisionManual() {
        // 2. Habilita la ventana (la hace visible)
        habilitarVentana();
        Gestor gestor = new Gestor();
        gestor.opcRegistrarResultadoDeRevisionManual(this);
    }

    public void habilitarVentana() {
        this.setVisible(true);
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

        btnSeleccionar = new JButton("Seleccionar Evento");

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

    // 🔹 Método renombrado y ahora llamado desde opcRegistrarResultadoDeRevisionManual()
    private void buscarEventosSismicos() {
        modelo.setRowCount(0);

        // ✅ Obtenemos los eventos autodetectados desde la base
        List<EventoSismico> eventos = EventoSismico.obtenerAutoDetectados();

        // ✅ Creamos el gestor y los ordenamos
        Gestor gestor = new Gestor();
        // listaEventos = gestor.ordenarEventosSismicos(eventos);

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
        // gestor.procesarSeleccion(eventoSeleccionado, 1);

        // ✅ Mostrar detalles en nueva ventana
        VentanaDetalleEvento detalle = new VentanaDetalleEvento(eventoSeleccionado);
        detalle.setVisible(true);
    }

    public void mostrarEventosEncontrados(List<EventoSismico> eventosSismicos) {
        modelo.setRowCount(0); // Limpia la tabla

        // 1. Guardar la lista de objetos de dominio para usarla después
        this.listaEventos = eventosSismicos;

        // 2. Mapear los objetos de dominio al formato de fila (Object[])
        for (EventoSismico e : this.listaEventos) {
            Object[] fila = {
                    e.getFechaHoraOcurrencia(),
                    e.getValorMagnitud(),
                    e.getLatitudEpicentro(),
                    e.getLongitudEpicentro(),
                    e.getLatitudHipocentro(),
                    e.getLongitudHipocentro(),
                    // ✅ Obtiene el nombre del estado delegado
                    e.getEstado()
            };
            modelo.addRow(fila);
        }
    }
}