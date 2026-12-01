package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import controladores.ServicioDatosIniciales;
import controladores.ServicioEstructura;

public class PanelInicio extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final Navegador navegador;
    private final ServicioEstructura servicioEstructura = new ServicioEstructura();

    public PanelInicio(final Navegador navegador) {
        this.navegador = navegador;
        setBorder(new EmptyBorder(35, 60, 35, 60));
        setLayout(new BorderLayout(0, 30));

        JLabel lblTitulo = new JLabel("Control de la actividad investigativa");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Dialog", Font.BOLD, 22));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setLayout(new GridLayout(2, 1, 0, 18));
        panelIzquierdo.add(crearBoton("Iniciar datos manualmente", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.DATOS_MANUALES);
            }
        }));
        panelIzquierdo.add(crearBoton("Iniciar datos automáticamente", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarDatosAutomaticamente();
            }
        }));

        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new GridLayout(2, 1, 0, 18));
        panelDerecho.add(crearBoton("Ver datos", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(Navegador.LISTADOS, "los datos");
            }
        }));
        panelDerecho.add(crearBoton("Ver reportes", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(Navegador.REPORTES, "los reportes");
            }
        }));

        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new GridLayout(1, 2, 50, 0));
        panelCentral.add(panelIzquierdo);
        panelCentral.add(panelDerecho);

        JPanel centrado = new JPanel();
        centrado.setLayout(new GridBagLayout());
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        centrado.add(panelCentral, restricciones);
        add(centrado, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel();
        panelInferior.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 5));
        JButton btnAyuda = crearBoton("Ayuda y Créditos", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.AYUDA);
            }
        });
        btnAyuda.setPreferredSize(new Dimension(200, 50));
        panelInferior.add(btnAyuda);
        JButton btnSalir = crearBoton("Salir", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.salir();
            }
        });
        btnSalir.setPreferredSize(new Dimension(200, 50));
        panelInferior.add(btnSalir);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setPreferredSize(new Dimension(300, 55));
        boton.addActionListener(accion);
        return boton;
    }

    private void iniciarDatosAutomaticamente() {
        try {
            boolean continuar = true;
            if (servicioEstructura.hayDatos()) {
                int respuesta = JOptionPane.showConfirmDialog(this,
                        "Ya existen datos registrados. ¿Desea reemplazarlos por los datos de prueba?",
                        "Iniciar datos automáticamente", JOptionPane.YES_NO_OPTION);
                continuar = respuesta == JOptionPane.YES_OPTION;
            }
            if (continuar) {
                ServicioDatosIniciales servicio = new ServicioDatosIniciales();
                servicio.cargarDatosDePrueba();
                JOptionPane.showMessageDialog(this, "Datos de prueba cargados correctamente.");
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void abrirSiHayDatos(String pantalla, String consulta) {
        try {
            if (servicioEstructura.hayDatos()) {
                navegador.mostrar(pantalla);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Debe iniciar los datos (manual o automáticamente) antes de consultar " + consulta + ".",
                        "Sin datos", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    @Override
    public String getTitulo() {
        return "";
    }

    @Override
    public void alMostrar() {
    }
}
