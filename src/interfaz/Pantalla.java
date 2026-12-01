package interfaz;


/**
 * Contenido que la ventana principal puede mostrar. Se crea una pantalla nueva
 * cada vez que se navega hasta ella, de modo que siempre aparece sin restos de
 * la visita anterior.
 */
public interface Pantalla {

    /** Título que se muestra encima de la pantalla (vacío si ella misma lo muestra). */
    String getTitulo();

    /** Se invoca justo después de mostrar la pantalla, para cargar los datos que necesita. */
    void alMostrar();
}
