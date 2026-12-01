package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import controladores.ServicioCurso;
import controladores.ServicioInvestigador;
import logica.CursoPosgrado;
import logica.Docente;
import logica.MatriculaCurso;

public class PanelMatricula extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JComboBox<CursoPosgrado> cmbCurso;
    private JComboBox<Docente> cmbDocente;
    private JTextField txtYear;

    private ServicioCurso servicioCurso = new ServicioCurso();
    private ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    private final Navegador navegador;

    public PanelMatricula(final Navegador navegador) {
        this.navegador = navegador;
        contentPane = this;
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setLayout(new BorderLayout(0, 10));

        JPanel panelCampos = new JPanel();
        panelCampos.setLayout(new GridLayout(3, 2, 8, 8));
        contentPane.add(panelCampos, BorderLayout.CENTER);

        panelCampos.add(new JLabel("Curso de posgrado:"));
        cmbCurso = new JComboBox<CursoPosgrado>();
        cmbCurso.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CursoPosgrado) {
                    setText(((CursoPosgrado) value).getTema());
                }
                return this;
            }
        });
        cmbCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarDocentesDisponibles();
            }
        });
        panelCampos.add(cmbCurso);

        panelCampos.add(new JLabel("Docente:"));
        cmbDocente = new JComboBox<Docente>();
        cmbDocente.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Docente) {
                    Docente d = (Docente) value;
                    setText(d.getNombre() + " (" + d.getCi() + ")");
                }
                return this;
            }
        });
        panelCampos.add(cmbDocente);

        panelCampos.add(new JLabel("Año:"));
        txtYear = new JTextField();
        panelCampos.add(txtYear);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        contentPane.add(panelBotones, BorderLayout.SOUTH);

        JButton btnMatricular = new JButton("Matricular");
        btnMatricular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                matricular();
            }
        });
        panelBotones.add(btnMatricular);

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
            cmbCurso.removeAllItems();
            for (int i = 0; i < servicioCurso.listarCursos().size(); i++) {
                cmbCurso.addItem(servicioCurso.listarCursos().get(i));
            }
            cargarDocentesDisponibles();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void cargarDocentesDisponibles() {
        try {
            cmbDocente.removeAllItems();
            CursoPosgrado curso = (CursoPosgrado) cmbCurso.getSelectedItem();
            if (curso != null) {
                ArrayList<Docente> docentes = servicioInvestigador.listarDocentes();
                for (int i = 0; i < docentes.size(); i++) {
                    Docente d = docentes.get(i);
                    if (puedeMatricularse(d, curso)) {
                        cmbDocente.addItem(d);
                    }
                }
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private boolean puedeMatricularse(Docente docente, CursoPosgrado curso) {
        boolean disponible = true;
        if (docente.equals(curso.getProfesor())) {
            disponible = false;
        }
        ArrayList<MatriculaCurso> matriculas = curso.getMatriculas();
        for (int i = 0; i < matriculas.size() && disponible; i++) {
            MatriculaCurso m = matriculas.get(i);
            if (m.getDocente().equals(docente) && m.estaAprobado()) {
                disponible = false;
            }
        }
        return disponible;
    }

    private void matricular() {
        try {
            CursoPosgrado curso = (CursoPosgrado) cmbCurso.getSelectedItem();
            Docente docente = (Docente) cmbDocente.getSelectedItem();
            int year = Validador.parsearEntero(txtYear.getText(), "año");
            MatriculaCurso matricula = servicioCurso.matricularDocenteEnCurso(docente, curso, year);
            JOptionPane.showMessageDialog(this, "Matrícula registrada: " + matricula
                    + "\nLa nota se asigna desde la ventana Curso de posgrado.");
            txtYear.setText("");
            cargarDocentesDisponibles();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
    @Override
    public String getTitulo() {
        return "Matrícula de posgrado";
    }

    @Override
    public void alMostrar() {
        cargarDatos();
    }
}
