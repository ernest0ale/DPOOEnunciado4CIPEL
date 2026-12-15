package interfaz;

import java.awt.Font;
import java.util.Enumeration;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

// Ajustes visuales comunes a toda la aplicación.
public final class Estilo {

    private static final float TAMANO_FUENTE = 14f;

    // Tamaños de fuente para los títulos, usados en toda la aplicación
    public static final float TITULO_GRANDE = 22f;
    public static final float TITULO_PANTALLA = 18f;
    public static final float TITULO_SECCION = 14f;

    private Estilo() {
    }

    // Aumenta el tamaño de todas las fuentes de los componentes, conservando su estilo.
    public static void ajustarFuentes() {
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            if (clave.toString().endsWith(".font")) {
                Font fuente = UIManager.getFont(clave);
                if (fuente != null) {
                    UIManager.put(clave, new FontUIResource(fuente.deriveFont(fuente.getStyle(), TAMANO_FUENTE)));
                }
            }
        }
    }

    // Fuente de título consistente para toda la aplicación
    public static Font fuenteTitulo(float tamano) {
        return new Font("Dialog", Font.BOLD, Math.round(tamano));
    }
}