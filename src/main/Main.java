package main;

import interfaz.util.ManejadorErrores;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import interfaz.ventanas.VentanaInicio;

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
                    VentanaInicio ventana = new VentanaInicio();
                    ventana.setVisible(true);
                } catch (RuntimeException ex) {
                    ManejadorErrores.mostrar(null, ex);
                }
            }
        });
    }
}
