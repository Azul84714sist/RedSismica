package main;

import resources.DatabaseInitializer;
import ui.VentanaPrincipal;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        System.out.println("Sistema Red Sísmica iniciado...");

        // ------------------------------------------------------------------
        // PASO CLAVE: Inicializa la base de datos (crea el .db y las tablas)
        // ------------------------------------------------------------------
        DatabaseInitializer.initialize();

        // ------------------------------------------------------------------
        // Lanza la interfaz gráfica principal (Swing)
        // ------------------------------------------------------------------
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
