package app;

import modelo.GestorAlquileres;
import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;


public class Main {

    public static void main(String[] args) {
        // Permite ejecutar también en modo consola con el argumento --consola
        if (args.length > 0 && "--consola".equalsIgnoreCase(args[0])) {
            GestorAlquileres gestorConsola = new GestorAlquileres();
            gestorConsola.cargarDatosIniciales();
            gestorConsola.mostrarMenu();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Usa el Look & Feel predeterminado si el del sistema no está disponible
        }

        SwingUtilities.invokeLater(() -> {
            GestorAlquileres gestor = new GestorAlquileres();
            gestor.cargarDatosIniciales();
            VentanaPrincipal ventana = new VentanaPrincipal(gestor);
            ventana.setVisible(true);
        });
    }
}
