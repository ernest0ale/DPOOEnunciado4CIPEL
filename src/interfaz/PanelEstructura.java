package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import controladores.ServicioEstructura;

// Registro de la estructura básica: facultad, departamentos y plan de estudios
public class PanelEstructura extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String FACULTAD = "Facultad";
    private static final String DEPARTAMENTO = "Departamento";
    private static final String PLAN = "Plan de estudios de maestr\u00EDa";

    private final JComboBox<String> cmbOperacion;
    private final CardLayout disposicion;
    private final JPanel panelOperacion;
    private final JLabel lblAviso;
    private final JButton btnRegistrar;

    private final JTextField txtFacultad;
    private final JTextField txtDepartamento;
    private final JTextField txtPlan;

    private final ServicioEstructura servicioEstructura = new ServicioEstructura();

    public PanelEstructura(final Navegador navegador) {
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new GridLayout(1, 2, 8, 8));
        panelSuperior.add(new JLabel("\u00BFQu\u00E9 desea registrar?"));
        cmbOperacion = new JComboBox<String>();
        cmbOperacion.addItem(FACULTAD);
        cmbOperacion.addItem(DEPARTAMENTO);
        cmbOperacion.addItem(PLAN);
        cmbOperacion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarOperacion();
            }
        });
        panelSuperior.add(cmbOperacion);
        add(Formularios.envolver(panelSuperior), BorderLayout.NORTH);

        txtFacultad = new JTextField();
        txtDepartamento = new JTextField();
        txtPlan = new JTextField();
        txtFacultad.setToolTipText("Nombre de la facultad, sin n\u00FAmeros");
        txtDepartamento.setToolTipText("Nombre del departamento, sin n\u00FAmeros");
        txtPlan.setToolTipText("Nombre del plan de estudios, sin n\u00FAmeros");

        disposicion = new CardLayout();
        panelOperacion = new JPanel(disposicion);
        panelOperacion.add(crearTarjeta("Nombre de la facultad:", txtFacultad), FACULTAD);
        panelOperacion.add(crearTarjeta("Nombre del departamento:", txtDepartamento), DEPARTAMENTO);
        panelOperacion.add(crearTarjeta("Nombre del plan de estudios:", txtPlan), PLAN);
        add(panelOperacion, BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setLayout(new BorderLayout(0, 6));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        btnRegistrar = new JButton("Crear facultad");
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        panelBotones.add(btnRegistrar);
        JButton btnVolver = new JButton("Volver");
        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.datosManuales);
            }
        });
        panelBotones.add(btnVolver);
        sur.add(panelBotones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    // Arma la tarjeta de una operación: su etiqueta y su campo
    private JPanel crearTarjeta(String etiqueta, Component campo) {
        JPanel formulario = new JPanel();
        formulario.setLayout(new GridLayout(1, 2, 8, 8));
        formulario.add(new JLabel(etiqueta));
        formulario.add(campo);
        return Formularios.envolver(formulario);
    }

    private void refrescarVista() {
        try {
            mostrarOperacion();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    // Muestra los campos de la operación elegida, el texto del botón y qué falta, si falta algo
    private void mostrarOperacion() {
        String operacion = (String) cmbOperacion.getSelectedItem();
        disposicion.show(panelOperacion, operacion);
        btnRegistrar.setText(textoBoton(operacion));
        lblAviso.setText(calcularAviso(operacion));
        if (!servicioEstructura.hayDatos()) {
            cmbOperacion.setToolTipText("Primero cree la facultad para habilitar departamento y plan.");
        } else if (servicioEstructura.hayPlan()) {
            cmbOperacion.setToolTipText("El plan ya existe; solo puede crear departamentos.");
        } else {
            cmbOperacion.setToolTipText(null);
        }
    }

    private String textoBoton(String operacion) {
        String texto = "Crear facultad";
        if (DEPARTAMENTO.equals(operacion)) {
            texto = "Crear departamento";
        } else if (PLAN.equals(operacion)) {
            texto = "Crear plan de estudios";
        }
        return texto;
    }

    private String calcularAviso(String operacion) {
        String aviso = " ";
        boolean hayFacultad = servicioEstructura.hayDatos();
        if (FACULTAD.equals(operacion)) {
            if (hayFacultad) {
                aviso = "Ya existe una facultad: solo puede haber una.";
            }
        } else if (!hayFacultad) {
            aviso = "Primero debe crear la facultad.";
        } else if (PLAN.equals(operacion) && servicioEstructura.hayPlan()) {
            aviso = "Ya existe un plan de estudios: solo puede haber uno.";
        }
        return aviso;
    }

    private void registrar() {
        try {
            String operacion = (String) cmbOperacion.getSelectedItem();
            String mensaje = "Registro realizado correctamente.";
            if (FACULTAD.equals(operacion)) {
                Validador.validarNombre(txtFacultad.getText(), "nombre de la facultad");
                servicioEstructura.crearFacultad(txtFacultad.getText());
                txtFacultad.setText("");
                mensaje = "Facultad creada correctamente.";
            } else if (DEPARTAMENTO.equals(operacion)) {
                Validador.validarNombre(txtDepartamento.getText(), "nombre del departamento");
                servicioEstructura.crearDepartamento(txtDepartamento.getText());
                txtDepartamento.setText("");
                mensaje = "Departamento creado correctamente.";
            } else {
                Validador.validarNombre(txtPlan.getText(), "nombre del plan");
                servicioEstructura.crearPlan(txtPlan.getText());
                txtPlan.setText("");
                mensaje = "Plan de estudios creado correctamente.";
            }
            refrescarVista();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    @Override
    public String getTitulo() {
        return "Estructura de la facultad y de la maestr\u00EDa";
    }

    @Override
    public void alMostrar() {
        refrescarVista();
    }
}