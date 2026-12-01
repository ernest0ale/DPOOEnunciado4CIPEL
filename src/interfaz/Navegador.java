package interfaz;


/**
 * Permite a las pantallas pedir a la ventana principal que muestre otra
 * pantalla en su lugar. Las constantes identifican cada pantalla.
 */
public interface Navegador {

    String INICIO = "inicio";
    String DATOS_MANUALES = "datosManuales";
    String ESTRUCTURA = "estructura";
    String INVESTIGADOR = "investigador";
    String CURSO = "curso";
    String MATRICULA = "matricula";
    String RESULTADO = "resultado";
    String LISTADOS = "listados";
    String REPORTES = "reportes";
    String AYUDA = "ayuda";

    void mostrar(String pantalla);

    void salir();
}
