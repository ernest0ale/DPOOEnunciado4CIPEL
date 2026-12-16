package main;

import interfaz.Estilo;
import interfaz.ManejadorErrores;
import interfaz.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread hilo, Throwable error) {
                JOptionPane.showMessageDialog(null,
                        "Se produjo un error inesperado: " + ManejadorErrores.obtenerMensaje(error),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    Estilo.ajustarFuentes();
                    VentanaPrincipal ventana = new VentanaPrincipal();
                    ventana.setVisible(true);
                    ventana.cargarDatosGuardados();
                } catch (RuntimeException ex) {
                    ManejadorErrores.mostrar(null, ex);
                }
            }
        });
    }
}
