package interfaz;

import java.awt.Component;
import logica.EntidadNoEncontradaException;
import logica.OperacionNoPermitidaException;
import logica.PersistenciaException;
import logica.ValidacionException;

public final class ManejadorErrores {

    private ManejadorErrores() {
    }

    public static void mostrar(Component padre, Exception ex) {
        String titulo = "Error";
        boolean esError = true;
        if (ex instanceof ValidacionException) {
            titulo = "Datos no v\u00E1lidos";
            esError = false;
        } else if (ex instanceof EntidadNoEncontradaException) {
            titulo = "Elemento no encontrado";
            esError = false;
        } else if (ex instanceof PersistenciaException) {
            titulo = "Datos guardados";
        } else if (ex instanceof OperacionNoPermitidaException) {
            titulo = "Operaci\u00F3n no permitida";
            esError = false;
        }
        Estilo.mostrarMensaje(padre, obtenerMensaje(ex), titulo, esError);
    }

    public static String obtenerMensaje(Throwable ex) {
        String mensaje = ex.getMessage();
        if (mensaje == null || mensaje.trim().isEmpty()) {
            mensaje = "Ocurri\u00F3 un error inesperado (" + ex.getClass().getSimpleName() + ").";
        }
        return mensaje;
    }
}