package interfaz;

import controladores.ServicioPersistencia;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/*
	Única ventana del programa. Cada pantalla se muestra dentro de ella,
	sustituyendo a la anterior; solo los mensajes de error y de confirmación
	aparecen encima en cuadros de diálogo.
 */
public class VentanaPrincipal extends JFrame implements Navegador {

    private static final long serialVersionUID = 1L;
    private static final String TITULO = "CIPEL - Control de Actividad Investigativa";

    private final JPanel contenido;

    public VentanaPrincipal() {
        setTitle(TITULO);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(860, 560));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        contenido = new JPanel();
        contenido.setLayout(new BorderLayout());
        setContentPane(contenido);
        setLocationRelativeTo(null);
        mostrar(INICIO);
    }

    @Override
    public void mostrar(String pantalla) {
        try {
            JPanel panel = crearPantalla(pantalla);
            Pantalla datos = (Pantalla) panel;
            contenido.removeAll();
            contenido.add(armarMarco(panel, datos.getTitulo(), margenLateral(pantalla)), BorderLayout.CENTER);
            if (datos.getTitulo().isEmpty()) {
                setTitle(TITULO);
            } else {
                setTitle(TITULO + " - " + datos.getTitulo());
            }
            contenido.revalidate();
            contenido.repaint();
            datos.alMostrar();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    // Carga los datos guardados en la sesión anterior; se invoca una vez, al abrir el programa.
    public void cargarDatosGuardados() {
        try {
            new ServicioPersistencia().cargar();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    @Override
    public void salir() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "\u00BFDesea cerrar el programa?", "Salir", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private JPanel crearPantalla(String pantalla) {
        JPanel panel = null;
        if (INICIO.equals(pantalla)) {
            panel = new PanelInicio(this);
        } else if (DATOS_MANUALES.equals(pantalla)) {
            panel = new PanelDatosManuales(this);
        } else if (ESTRUCTURA.equals(pantalla)) {
            panel = new PanelEstructura(this);
        } else if (INVESTIGADOR.equals(pantalla)) {
            panel = new PanelInvestigador(this);
        } else if (LINEA.equals(pantalla)) {
            panel = new PanelLinea(this);
        } else if (CURSO.equals(pantalla)) {
            panel = new PanelCurso(this);
        } else if (RESULTADO.equals(pantalla)) {
            panel = new PanelResultado(this);
        } else if (LISTADOS.equals(pantalla)) {
            panel = new PanelListados(this);
        } else if (REPORTES.equals(pantalla)) {
            panel = new PanelReportes(this);
        } else if (AYUDA.equals(pantalla)) {
            panel = new PanelAyuda(this);
        } else {
            throw new IllegalArgumentException("Pantalla desconocida: " + pantalla);
        }
        return panel;
    }

    private int margenLateral(String pantalla) {
        int margen = 0;
        if (DATOS_MANUALES.equals(pantalla)) {
            margen = 180;
        } else if (ESTRUCTURA.equals(pantalla) || INVESTIGADOR.equals(pantalla) || LINEA.equals(pantalla)
                || CURSO.equals(pantalla) || MATRICULA_MAESTRIA.equals(pantalla)
                || RESULTADO.equals(pantalla)) {
            margen = 120;
        }
        return margen;
    }

    private JPanel armarMarco(JPanel panel, String titulo, int margen) {
        JPanel marco = new JPanel();
        marco.setLayout(new BorderLayout());
        if (!titulo.isEmpty()) {
            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
            lblTitulo.setFont(new Font("Dialog", Font.BOLD, 18));
            lblTitulo.setBorder(new EmptyBorder(14, 10, 6, 10));
            marco.add(lblTitulo, BorderLayout.NORTH);
        }
        if (margen > 0) {
            JPanel centrado = new JPanel();
            centrado.setLayout(new GridBagLayout());
            GridBagConstraints restricciones = new GridBagConstraints();
            restricciones.fill = GridBagConstraints.HORIZONTAL;
            restricciones.weightx = 1;
            restricciones.insets = new Insets(0, margen, 0, margen);
            centrado.add(panel, restricciones);
            marco.add(centrado, BorderLayout.CENTER);
        } else {
            marco.add(panel, BorderLayout.CENTER);
        }
        return marco;
    }
}
