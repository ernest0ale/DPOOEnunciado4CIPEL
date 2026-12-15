package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import controladores.ServicioCurso;
import controladores.ServicioEstructura;
import controladores.ServicioInvestigador;
import logica.CursoPosgrado;
import logica.Docente;
import logica.MatriculaCurso;
import logica.ValidacionException;

// Pestaña para matricular a un docente en un curso de posgrado y, opcionalmente, en la maestría
public class PestanaMatricula extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final JComboBox<CursoPosgrado> cmbCurso;
    private final JComboBox<Docente> cmbDocente;
    private final JTextField txtYear;
    private final JCheckBox chkMatriculaMaestria;
    private final JLabel lblAviso;

    private final ServicioCurso servicioCurso = new ServicioCurso();
    private final ServicioInvestigador servicioInvestigador = new ServicioInvestigador();
    private final ServicioEstructura servicioEstructura = new ServicioEstructura();

    public PestanaMatricula() {
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setLayout(new GridLayout(4, 2, 8, 8));
        
        campos.add(new JLabel("Curso en el que se matricula:"));
        cmbCurso = Formularios.comboCursos();
        cmbCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarDocentesDisponibles();
            }
        });
        campos.add(cmbCurso);
        
        campos.add(new JLabel("Docente a matricular:"));
        cmbDocente = Formularios.comboDocentes();
        campos.add(cmbDocente);
        
        campos.add(new JLabel("A\u00F1o de la matr\u00EDcula (ej. 2026):"));
        txtYear = new JTextField();
        campos.add(txtYear);
        
        campos.add(new JLabel("Matricular en la maestr\u00EDa:"));
        chkMatriculaMaestria = new JCheckBox("S\u00ED, inscribir en el programa");
        campos.add(chkMatriculaMaestria);
        
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnMatricular = new JButton("Matricular docente");
        btnMatricular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                matricular();
            }
        });
        sur.add(btnMatricular, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        cmbCurso.setToolTipText("Curso en el que se matricula el docente");
        cmbDocente.setToolTipText("Solo docentes que no son el profesor y no aprobaron el curso");
        txtYear.setToolTipText("A\u00F1o de la matr\u00EDcula, por ejemplo 2026");
        chkMatriculaMaestria.setToolTipText("Marque para inscribir tambi\u00E9n al docente en la maestr\u00EDa");
    }

    @Override
    public void actualizar() {
        try {
            cmbCurso.removeAllItems();
            ArrayList<CursoPosgrado> cursos = servicioCurso.listarCursos();
            for (int i = 0; i < cursos.size(); i++) {
                cmbCurso.addItem(cursos.get(i));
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
            if (curso == null) {
                lblAviso.setText("No hay cursos: cree uno primero en la pesta\u00F1a Crear curso.");
            } else if (cmbDocente.getItemCount() == 0) {
                lblAviso.setText("No hay docentes disponibles para este curso.");
            } else {
                lblAviso.setText(" ");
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
            int year = Validador.parsearEntero(txtYear.getText(), "a\u00F1o");
            
            boolean matricularMaestria = chkMatriculaMaestria.isSelected();
            if (matricularMaestria) {
                if (!servicioEstructura.hayPlan()) {
                    throw new ValidacionException("No se puede matricular en la maestr\u00EDa porque no existe un plan de estudios.");
                }
                if (servicioEstructura.buscarMatriculaMaestria(docente) != null) {
                    throw new ValidacionException("El docente ya estaba matriculado en la maestr\u00EDa.");
                }
            }
            
            MatriculaCurso matricula = servicioCurso.matricularDocenteEnCurso(docente, curso, year);
            String mensaje = "Matr\u00EDcula registrada: " + matricula;
            
            if (matricularMaestria) {
                servicioEstructura.matricularDocenteEnMaestria(docente);
                mensaje = mensaje + "\nAdem\u00E1s, el docente fue matriculado en la maestr\u00EDa.";
            }
            
            txtYear.setText("");
            chkMatriculaMaestria.setSelected(false);
            cargarDocentesDisponibles();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}