package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import controladores.SistemaCipel;
import logica.CursoPosgrado;
import logica.Docente;
import logica.MatriculaCurso;
import logica.ValidacionException;

// Página para asignar la nota de un docente matriculado en un curso.
public class PestanaNotas extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JComboBox<CursoPosgrado> cmbCurso;
    private final JLabel lblProfesor;
    private final JComboBox<MatriculaCurso> cmbMatriculado;
    private final JTextField txtNota;
    private final JLabel lblAviso;
    private boolean actualizandoMatriculados = false;

    public PestanaNotas() {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setBackground(Estilo.FONDO_PANEL);
        campos.setLayout(new GridLayout(4, 2, 10, 10));
        campos.setBorder(new EmptyBorder(12, 12, 12, 12));

        campos.add(Formularios.etiqueta("Curso:"));
        cmbCurso = Formularios.comboCursos();
        cmbCurso.setToolTipText("Curso cuyo rendimiento se va a evaluar");
        cmbCurso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarMatriculados();
            }
        });
        campos.add(cmbCurso);

        campos.add(Formularios.etiqueta("Profesor a cargo:"));
        lblProfesor = new JLabel("-");
        lblProfesor.setForeground(Estilo.TEXTO);
        lblProfesor.setFont(Estilo.fuenteFormulario());
        campos.add(lblProfesor);

        campos.add(Formularios.etiqueta("Docente matriculado:"));
        cmbMatriculado = Formularios.combo("Docente matriculado en el curso");
        cmbMatriculado.setRenderer(new RenderizadorMatricula());
        cmbMatriculado.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (!actualizandoMatriculados && e.getStateChange() == ItemEvent.SELECTED) {
                    autocompletarNota();
                }
            }
        });
        campos.add(cmbMatriculado);

        campos.add(Formularios.etiqueta("Nota (de 2 a 5):"));
        txtNota = Formularios.campo("Nota entera entre 2 y 5");
        campos.add(txtNota);

        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnNota = Formularios.botonPrimario("Asignar nota");
        btnNota.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                asignarNota();
            }
        });
        sur.add(btnNota, BorderLayout.SOUTH);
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
            actualizarMatriculados();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void actualizarMatriculados() {
        try {
            actualizandoMatriculados = true;
            cmbMatriculado.removeAllItems();
            CursoPosgrado curso = (CursoPosgrado) cmbCurso.getSelectedItem();
            if (curso == null) {
                lblProfesor.setText("-");
                lblAviso.setText("No hay cursos: cree uno primero.");
            } else {
                lblProfesor.setText(curso.getProfesor().getNombre());
                for (int i = 0; i < curso.getMatriculas().size(); i++) {
                    cmbMatriculado.addItem(curso.getMatriculas().get(i));
                }
                if (cmbMatriculado.getItemCount() == 0) {
                    lblAviso.setText("Este curso no tiene docentes matriculados: matricule primero.");
                } else {
                    lblAviso.setText(" ");
                }
            }
            actualizandoMatriculados = false;
            autocompletarNota();
        } catch (RuntimeException ex) {
            actualizandoMatriculados = false;
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void autocompletarNota() {
        MatriculaCurso m = (MatriculaCurso) cmbMatriculado.getSelectedItem();
        if (m != null && m.estaEvaluada()) {
            txtNota.setText(String.valueOf(m.getNota()));
        } else {
            txtNota.setText("");
        }
    }

    private void asignarNota() {
        try {
            CursoPosgrado curso = (CursoPosgrado) cmbCurso.getSelectedItem();
            MatriculaCurso matricula = (MatriculaCurso) cmbMatriculado.getSelectedItem();
            if (curso == null) {
                throw new ValidacionException("Debe seleccionar un curso.");
            }
            if (matricula == null) {
                throw new ValidacionException("El curso no tiene docentes matriculados.");
            }
            int nota = Validador.parsearEntero(txtNota.getText(), "nota");
            sistema.emitirNota(curso.getProfesor(), matricula, nota);
            txtNota.setText("");
            actualizarMatriculados();
            Estilo.mostrarMensaje(this, "Nota asignada correctamente.", "\u00C9xito", false);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private static class RenderizadorMatricula extends Estilo.ComboOscuro {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            setFont(Estilo.fuenteFormulario());
            if (valor instanceof MatriculaCurso) {
                Docente d = ((MatriculaCurso) valor).getDocente();
                setText(d.getNombre() + " (" + d.getCi() + ")");
            }
            return this;
        }
    }
}