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
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import logica.CursoPosgrado;
import logica.Docente;
import logica.MatriculaCurso;
import logica.ValidacionException;
import controladores.SistemaCipel;

// Página para matricular a un docente en un curso de posgrado y, opcionalmente, en la maestría.
public class PestanaMatricula extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JComboBox<CursoPosgrado> cmbCurso;
    private final JComboBox<Docente> cmbDocente;
    private final JTextField txtYear;
    private final JCheckBox chkMatriculaMaestria;
    private final JLabel lblAviso;

    public PestanaMatricula() {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setBackground(Estilo.FONDO_PANEL);
        campos.setLayout(new GridLayout(4, 2, 8, 8));
        campos.setBorder(new EmptyBorder(10, 10, 10, 10));

        campos.add(Formularios.etiqueta("Curso en el que se matricula:"));
        cmbCurso = Formularios.comboCursos();
        cmbCurso.setToolTipText("Curso en el que se matricula el docente");
        cmbCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarDocentesDisponibles();
            }
        });
        campos.add(cmbCurso);

        campos.add(Formularios.etiqueta("Docente a matricular:"));
        cmbDocente = Formularios.comboDocentes();
        cmbDocente.setToolTipText("Solo docentes que no son el profesor y no aprobaron el curso");
        campos.add(cmbDocente);

        campos.add(Formularios.etiqueta("A\u00F1o de la matr\u00EDcula (ej. 2026):"));
        txtYear = Formularios.campo("A\u00F1o de la matr\u00EDcula, por ejemplo 2026");
        campos.add(txtYear);

        campos.add(Formularios.etiqueta("Matricular en la maestr\u00EDa:"));
        chkMatriculaMaestria = new JCheckBox("S\u00ED, inscribir en el programa");
        chkMatriculaMaestria.setBackground(Estilo.FONDO_PANEL);
        chkMatriculaMaestria.setForeground(Estilo.TEXTO);
        chkMatriculaMaestria.setToolTipText("Marque para inscribir tambi\u00E9n al docente en la maestr\u00EDa");
        campos.add(chkMatriculaMaestria);

        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnMatricular = Formularios.botonPrimario("Matricular docente");
        btnMatricular.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                matricular();
            }
        });
        sur.add(btnMatricular, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        try {
            cmbCurso.removeAllItems();
            ArrayList<CursoPosgrado> cursos = sistema.listarCursos();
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
                ArrayList<Docente> docentes = sistema.listarDocentes();
                for (int i = 0; i < docentes.size(); i++) {
                    Docente d = docentes.get(i);
                    if (puedeMatricularse(d, curso)) {
                        cmbDocente.addItem(d);
                    }
                }
            }
            if (curso == null) {
                lblAviso.setText("No hay cursos: cree uno primero en la p\u00E1gina Crear curso.");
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
                if (!sistema.hayPlan()) {
                    throw new ValidacionException("No se puede matricular en la maestr\u00EDa porque no existe un plan de estudios.");
                }
                if (sistema.buscarMatriculaMaestria(docente) != null) {
                    throw new ValidacionException("El docente ya estaba matriculado en la maestr\u00EDa.");
                }
            }

            MatriculaCurso matricula = sistema.matricularDocenteEnCurso(docente, curso, year);
            String mensaje = "Matr\u00EDcula registrada: " + matricula;

            if (matricularMaestria) {
                sistema.matricularDocenteEnMaestria(docente);
                mensaje = mensaje + "\nAdem\u00E1s, el docente fue matriculado en la maestr\u00EDa.";
            }

            txtYear.setText("");
            chkMatriculaMaestria.setSelected(false);
            cargarDocentesDisponibles();
            Estilo.mostrarMensaje(this, mensaje, "Aviso", false);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}