package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import controladores.ServicioCurso;
import controladores.ServicioInvestigador;
import logica.CursoPosgrado;
import logica.Docente;

// Pestaña para crear un curso del plan de estudios
public class PestanaCrearCurso extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final JTextField txtTema;
    private final JTextField txtObjetivos;
    private final JTextField txtCreditos;
    private final JComboBox<Docente> cmbProfesor;
    private final JLabel lblAviso;

    private final ServicioCurso servicioCurso = new ServicioCurso();
    private final ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    public PestanaCrearCurso() {
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setLayout(new GridLayout(4, 2, 8, 8));
        campos.add(new JLabel("Tema del curso (su nombre):"));
        txtTema = new JTextField();
        campos.add(txtTema);
        campos.add(new JLabel("Objetivos del curso:"));
        txtObjetivos = new JTextField();
        campos.add(txtObjetivos);
        campos.add(new JLabel("Cr\u00E9ditos (n\u00FAmero entero):"));
        txtCreditos = new JTextField();
        campos.add(txtCreditos);
        campos.add(new JLabel("Profesor a cargo (docente Doctor):"));
        cmbProfesor = Formularios.comboDocentes();
        campos.add(cmbProfesor);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnCrear = new JButton("Crear curso");
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crearCurso();
            }
        });
        sur.add(btnCrear, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        txtTema.setToolTipText("Nombre del curso, sin n\u00FAmeros");
        txtObjetivos.setToolTipText("Objetivos del curso");
        txtCreditos.setToolTipText("N\u00FAmero entero positivo");
        cmbProfesor.setToolTipText("Solo docentes con categor\u00EDa cient\u00EDfica Doctor");
    }

    @Override
    public void actualizar() {
        try {
            cmbProfesor.removeAllItems();
            ArrayList<Docente> docentes = servicioInvestigador.listarDocentes();
            for (int i = 0; i < docentes.size(); i++) {
                if (docentes.get(i).puedeImpartir()) {
                    cmbProfesor.addItem(docentes.get(i));
                }
            }
            if (servicioCurso.getPlan() == null) {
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
            CursoPosgrado curso = servicioCurso.crearCurso(
                    txtTema.getText(), txtObjetivos.getText(), creditos,
                    (Docente) cmbProfesor.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Curso creado: " + curso);
            txtTema.setText("");
            txtObjetivos.setText("");
            txtCreditos.setText("");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}
