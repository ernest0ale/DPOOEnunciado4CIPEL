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
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import controladores.SistemaCipel;

public class PanelEstructura extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String FACULTAD = "Facultad";
    private static final String DEPARTAMENTO = "Departamento";
    private static final String PLAN = "Plan de estudios de maestr\u00EDa";

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JComboBox<String> cmbOperacion;
    private final CardLayout disposicion;
    private final JPanel panelOperacion;
    private final JLabel lblAviso;
    private final JButton btnRegistrar;
    private final JTextField txtFacultad;
    private final JTextField txtDepartamento;
    private final JTextField txtPlan;

    public PanelEstructura(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(Estilo.FONDO_PANEL);
        panelSuperior.setLayout(new GridLayout(1, 2, 8, 8));
        panelSuperior.setBorder(new EmptyBorder(8, 8, 8, 8));
        panelSuperior.add(Formularios.etiqueta("\u00BFQu\u00E9 desea registrar?"));
        cmbOperacion = Formularios.combo("Elija la operaci\u00F3n a registrar");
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
        add(panelSuperior, BorderLayout.NORTH);

        txtFacultad = Formularios.campo("Nombre de la facultad, sin n\u00FAmeros");
        txtDepartamento = Formularios.campo("Nombre del departamento, sin n\u00FAmeros");
        txtPlan = Formularios.campo("Nombre del plan de estudios, sin n\u00FAmeros");

        disposicion = new CardLayout();
        panelOperacion = new JPanel(disposicion);
        panelOperacion.setBackground(Estilo.FONDO);
        panelOperacion.add(crearTarjeta("Nombre de la facultad:", txtFacultad), FACULTAD);
        panelOperacion.add(crearTarjeta("Nombre del departamento:", txtDepartamento), DEPARTAMENTO);
        panelOperacion.add(crearTarjeta("Nombre del plan de estudios:", txtPlan), PLAN);
        add(panelOperacion, BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 6));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Estilo.FONDO);
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        btnRegistrar = Formularios.botonPrimario("Crear facultad");
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        panelBotones.add(btnRegistrar);
        JButton btnVolver = Formularios.botonSecundario("Volver");
        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.inicio);
            }
        });
        panelBotones.add(btnVolver);
        sur.add(panelBotones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    private JPanel crearTarjeta(String etiqueta, Component campo) {
        JPanel formulario = new JPanel();
        formulario.setBackground(Estilo.FONDO_PANEL);
        formulario.setLayout(new GridLayout(1, 2, 8, 8));
        formulario.setBorder(new EmptyBorder(10, 10, 10, 10));
        formulario.add(Formularios.etiqueta(etiqueta));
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

    private void mostrarOperacion() {
        String operacion = (String) cmbOperacion.getSelectedItem();
        disposicion.show(panelOperacion, operacion);
        btnRegistrar.setText(textoBoton(operacion));
        lblAviso.setText(calcularAviso(operacion));
        if (!sistema.hayDatos()) {
            cmbOperacion.setToolTipText("Primero cree la facultad para habilitar departamento y plan.");
        } else if (sistema.hayPlan()) {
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
        boolean hayFacultad = sistema.hayDatos();
        if (FACULTAD.equals(operacion)) {
            if (hayFacultad) {
                aviso = "Ya existe una facultad: solo puede haber una.";
            }
        } else if (!hayFacultad) {
            aviso = "Primero debe crear la facultad.";
        } else if (PLAN.equals(operacion) && sistema.hayPlan()) {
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
                sistema.crearFacultad(txtFacultad.getText());
                txtFacultad.setText("");
                mensaje = "Facultad creada correctamente.";
            } else if (DEPARTAMENTO.equals(operacion)) {
                Validador.validarNombre(txtDepartamento.getText(), "nombre del departamento");
                sistema.crearDepartamento(txtDepartamento.getText());
                txtDepartamento.setText("");
                mensaje = "Departamento creado correctamente.";
            } else {
                Validador.validarNombre(txtPlan.getText(), "nombre del plan");
                sistema.crearPlan(txtPlan.getText());
                txtPlan.setText("");
                mensaje = "Plan de estudios creado correctamente.";
            }
            refrescarVista();
            Estilo.mostrarMensaje(this, mensaje, "Aviso", false);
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