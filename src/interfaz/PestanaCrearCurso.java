package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import logica.CursoPosgrado;
import logica.Docente;
import controladores.SistemaCipel;

// Página para crear un curso del plan de estudios.
public class PestanaCrearCurso extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JTextField txtTema;
    private final JTextField txtObjetivos;
    private final JTextField txtCreditos;
    private final JComboBox<Docente> cmbProfesor;
    private final JLabel lblAviso;

    public PestanaCrearCurso() {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setBackground(Estilo.FONDO_PANEL);
        campos.setLayout(new GridLayout(4, 2, 8, 8));
        campos.setBorder(new EmptyBorder(10, 10, 10, 10));
        campos.add(Formularios.etiqueta("Tema del curso (su nombre):"));
        txtTema = Formularios.campo("Nombre del curso, sin n\u00FAmeros");
        campos.add(txtTema);
        campos.add(Formularios.etiqueta("Objetivos del curso:"));
        txtObjetivos = Formularios.campo("Objetivos del curso");
        campos.add(txtObjetivos);
        campos.add(Formularios.etiqueta("Cr\u00E9ditos (n\u00FAmero entero):"));
        txtCreditos = Formularios.campo("N\u00FAmero entero positivo");
        campos.add(txtCreditos);
        campos.add(Formularios.etiqueta("Profesor a cargo (docente Doctor):"));
        cmbProfesor = Formularios.comboDocentes();
        cmbProfesor.setToolTipText("Solo docentes con categor\u00EDa cient\u00EDfica Doctor");
        campos.add(cmbProfesor);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnCrear = Formularios.botonPrimario("Crear curso");
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crearCurso();
            }
        });
        sur.add(btnCrear, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        try {
            cmbProfesor.removeAllItems();
            ArrayList<Docente> docentes = sistema.listarDocentes();
            for (int i = 0; i < docentes.size(); i++) {
                if (docentes.get(i).puedeImpartir()) {
                    cmbProfesor.addItem(docentes.get(i));
                }
            }
            if (sistema.getPlan() == null) {
                lblAviso.setText("Falta el plan de estudios: cr\u00E9elo primero en Estructura.");
            } else if (cmbProfesor.getItemCount() == 0) {
                lblAviso.setText("No hay docentes con categor\u00EDa cient\u00EDfica Doctor. Reg\u00EDstrelos en Investigadores.");
            } else {
                lblAviso.setText(" ");
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void crearCurso() {
        try {
            Validador.validarNombre(txtTema.getText(), "nombre del curso");
            int creditos = Validador.parsearEntero(txtCreditos.getText(), "cr\u00E9ditos");
            CursoPosgrado curso = sistema.crearCurso(
                    txtTema.getText(), txtObjetivos.getText(), creditos,
                    (Docente) cmbProfesor.getSelectedItem());
            Estilo.mostrarMensaje(this, "Curso creado: " + curso, "Aviso", false);
            txtTema.setText("");
            txtObjetivos.setText("");
            txtCreditos.setText("");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}