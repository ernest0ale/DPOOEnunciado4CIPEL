package interfaz;

/*
    Contenido que la ventana principal puede mostrar. Se crea una pantalla nueva
    cada vez que se navega hasta ella, de modo que siempre aparece sin restos de
    la visita anterior.
 */
public interface Pantalla {

    String getTitulo();

    void alMostrar();
}