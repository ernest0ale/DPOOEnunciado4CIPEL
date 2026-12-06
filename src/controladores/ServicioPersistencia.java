package controladores;

import java.nio.file.Path;
import logica.SistemaCipel;

/** Intermediario entre la interfaz y el guardado de datos en el archivo de texto. */
public class ServicioPersistencia {

    private final SistemaCipel sistema;

    public ServicioPersistencia() {
        this.sistema = SistemaCipel.getInstancia();
    }

    /** Carga los datos guardados al abrir el programa; devuelve false si todavía no hay ninguno. */
    public boolean cargar() {
        return this.sistema.cargar();
    }

    public Path getRuta() {
        return this.sistema.getRutaDatos();
    }
}
