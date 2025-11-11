package ui;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private JButton btnRegistrarResultado;
    private JButton btnVerEventos;
    private JButton btnSalir;

    public VentanaPrincipal() {
        setTitle("Red Sísmica - Panel del Analista");
        setSize(500, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 1, 10, 10));

        btnRegistrarResultado = new JButton("Registrar Resultado de Revisión Manual");
        btnVerEventos = new JButton("Ver Eventos Sísmicos");
        btnSalir = new JButton("Salir");

        btnRegistrarResultado.addActionListener(e -> {
            VentanaEventos ventanaEventos = new VentanaEventos();
            // ventanaEventos.setVisible(true);
            ventanaEventos.opcRegistrarResultadoDeRevisionManual();
        });

        btnSalir.addActionListener(e -> dispose());

        panel.add(btnRegistrarResultado);
        panel.add(btnVerEventos);
        panel.add(btnSalir);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
