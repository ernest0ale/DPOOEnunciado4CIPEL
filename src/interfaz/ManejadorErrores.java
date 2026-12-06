package interfaz;

import java.awt.Component;
import javax.swing.JOptionPane;
import logica.EntidadNoEncontradaException;
import logica.OperacionNoPermitidaException;
import logica.PersistenciaException;
import logica.ValidacionException;

public final class ManejadorErrores {

    private ManejadorErrores() {
    }

    public static void mostrar(Component padre, Exception ex) {
        String titulo = "Error";
        int tipo = JOptionPane.ERROR_MESSAGE;
        if (ex instanceof ValidacionException) {
            titulo = "Datos no v\u00E1lidos";
            tipo = JOptionPane.WARNING_MESSAGE;
        } else if (ex instanceof EntidadNoEncontradaException) {
            titulo = "Elemento no encontrado";
            tipo = JOptionPane.WARNING_MESSAGE;
        } else if (ex instanceof PersistenciaException) {
            titulo = "Datos guardados";
        } else if (ex instanceof OperacionNoPermitidaException) {
            titulo = "Operaci\u00F3n no permitida";
            tipo = JOptionPane.WARNING_MESSAGE;
        }
        JOptionPane.showMessageDialog(padre, obtenerMensaje(ex), titulo, tipo);
    }

    public static String obtenerMensaje(Throwable ex) {
        String mensaje = ex.getMessage();
        if (mensaje == null || mensaje.trim().isEmpty()) {
            mensaje = "Ocurri\u00F3 un error inesperado (" + ex.getClass().getSimpleName() + ").";
        }
        return mensaje;
    }
}
