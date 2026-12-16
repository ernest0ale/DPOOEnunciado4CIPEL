package interfaz;

import javax.swing.JFrame;

/*
    Permite a las pantallas pedir a la ventana principal que muestre otra
    pantalla en su lugar. Las constantes identifican cada pantalla.
 */
public interface Navegador {

    String inicio = "inicio";
    String datosManuales = "datosManuales";
    String estructura = "estructura";
    String investigador = "investigador";
    String linea = "linea";
    String curso = "curso";
    String resultado = "resultado";
    String listados = "listados";
    String reportes = "reportes";
    String ayuda = "ayuda";

    void mostrar(String pantalla);

    void salir();

    JFrame getVentana();
}