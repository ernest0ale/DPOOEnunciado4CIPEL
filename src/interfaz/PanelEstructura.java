package interfaz;

import java.awt.BorderLayout;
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
import controladores.ServicioInvestigador;
import logica.Docente;
import logica.Investigador;
import logica.LineaInvestigacion;

public class PanelEstructura extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String FACULTAD = "Facultad";
    private static final String DEPARTAMENTO = "Departamento";
    private static final String LINEA = "Línea de investigación";
    private static final String PLAN = "Plan de estudios";
    private static final String MATRICULA = "Matrícula en la maestría";
    private static final String PARTICIPACION = "Participación en una línea";

    private JPanel contentPane;
    private JComboBox<String> cmbEntidad;
    private JTextField txtNombre;
    private JComboBox<Docente> cmbDocente;
    private JComboBox<Investigador> cmbInvestigador;
    private JComboBox<LineaInvestigacion> cmbLinea;

    private ServicioEstructura servicioEstructura = new ServicioEstructura();
    private ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    private final Navegador navegador;

    public PanelEstructura(final Navegador navegador) {
        this.navegador = navegador;
        contentPane = this;
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setLayout(new BorderLayout(0, 10));

        JPanel panelCampos = new JPanel();
        panelCampos.setLayout(new GridLayout(5, 2, 8, 8));
        contentPane.add(panelCampos, BorderLayout.CENTER);

        panelCampos.add(new JLabel("Operación:"));
        cmbEntidad = new JComboBox<String>();
        cmbEntidad.addItem(FACULTAD);
        cmbEntidad.addItem(DEPARTAMENTO);
        cmbEntidad.addItem(LINEA);
        cmbEntidad.addItem(PLAN);
        cmbEntidad.addItem(MATRICULA);
        cmbEntidad.addItem(PARTICIPACION);
        cmbEntidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCampos();
            }
        });
        panelCampos.add(cmbEntidad);

        panelCampos.add(new JLabel("Nombre (o tema de la participación):"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("Docente (responsable o matriculado):"));
        cmbDocente = new JComboBox<Docente>();
        panelCampos.add(cmbDocente);

        panelCampos.add(new JLabel("Investigador:"));
        cmbInvestigador = new JComboBox<Investigador>();
        panelCampos.add(cmbInvestigador);

        panelCampos.add(new JLabel("Línea de investigación:"));
        cmbLinea = new JComboBox<LineaInvestigacion>();
        panelCampos.add(cmbLinea);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        contentPane.add(panelBotones, BorderLayout.SOUTH);

        JButton btnCrear = new JButton("Registrar");
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        panelBotones.add(btnCrear);

        JButton btnCerrar = new JButton("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.DATOS_MANUALES);
            }
        });
        panelBotones.add(btnCerrar);
    }

    private void cargarDatos() {
        try {
            cmbDocente.removeAllItems();
            cmbInvestigador.removeAllItems();
            for (int i = 0; i < servicioInvestigador.listarInvestigadores().size(); i++) {
                Investigador inv = servicioInvestigador.listarInvestigadores().get(i);
                cmbInvestigador.addItem(inv);
                if (inv instanceof Docente) {
                    cmbDocente.addItem((Docente) inv);
                }
            }
            cmbLinea.removeAllItems();
            for (int i = 0; i < servicioEstructura.listarLineas().size(); i++) {
                cmbLinea.addItem(servicioEstructura.listarLineas().get(i));
            }
            actualizarCampos();
    
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void actualizarCampos() {
        String tipo = (String) cmbEntidad.getSelectedItem();
        boolean usaNombre = !MATRICULA.equals(tipo);
        boolean usaDocente = LINEA.equals(tipo) || MATRICULA.equals(tipo);
        boolean usaParticipacion = PARTICIPACION.equals(tipo);
        txtNombre.setEnabled(usaNombre);
        cmbDocente.setEnabled(usaDocente);
        cmbInvestigador.setEnabled(usaParticipacion);
        cmbLinea.setEnabled(usaParticipacion);
    }

    private void registrar() {
        try {
            String tipo = (String) cmbEntidad.getSelectedItem();
            String mensaje = "Registro realizado correctamente.";
            if (FACULTAD.equals(tipo)) {
                Validador.validarNombre(txtNombre.getText(), "nombre de la facultad");
                servicioEstructura.crearFacultad(txtNombre.getText());
                mensaje = "Facultad creada correctamente.";
            } else if (DEPARTAMENTO.equals(tipo)) {
                Validador.validarNombre(txtNombre.getText(), "nombre del departamento");
                servicioEstructura.crearDepartamento(txtNombre.getText());
                mensaje = "Departamento creado correctamente.";
            } else if (LINEA.equals(tipo)) {
                Validador.validarNombre(txtNombre.getText(), "nombre de la línea");
                LineaInvestigacion linea = servicioEstructura.crearLinea(txtNombre.getText(),
                        (Docente) cmbDocente.getSelectedItem());
                cmbLinea.addItem(linea);
                mensaje = "Línea creada correctamente.";
            } else if (PLAN.equals(tipo)) {
                Validador.validarNombre(txtNombre.getText(), "nombre del plan");
                servicioEstructura.crearPlan(txtNombre.getText());
                mensaje = "Plan de estudios creado correctamente.";
            } else if (MATRICULA.equals(tipo)) {
                servicioEstructura.matricularDocenteEnMaestria((Docente) cmbDocente.getSelectedItem());
                mensaje = "Docente matriculado en la maestría.";
            } else {
                Validador.validarNombre(txtNombre.getText(), "tema de la participación");
                servicioEstructura.agregarParticipacion((Investigador) cmbInvestigador.getSelectedItem(),
                        (LineaInvestigacion) cmbLinea.getSelectedItem(), txtNombre.getText());
                mensaje = "Participación registrada correctamente.";
            }
            JOptionPane.showMessageDialog(this, mensaje);
            txtNombre.setText("");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
    @Override
    public String getTitulo() {
        return "Gestión de Estructura";
    }

    @Override
    public void alMostrar() {
        cargarDatos();
    }
}
