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

import controladores.ServicioEstructura;
import controladores.ServicioInvestigador;
import logica.Docente;

// Pestaña para crear una línea de investigación con su docente responsable
public class PestanaCrearLinea extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final JTextField txtLinea;
    private final JComboBox<Docente> cmbResponsable;
    private final JLabel lblAviso;

    private final ServicioEstructura servicioEstructura = new ServicioEstructura();
    private final ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    public PestanaCrearLinea() {
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setLayout(new GridLayout(2, 2, 8, 8));
        campos.add(new JLabel("Nombre de la l\u00EDnea de investigaci\u00F3n:"));
        txtLinea = new JTextField();
        campos.add(txtLinea);
        campos.add(new JLabel("Docente responsable de la l\u00EDnea:"));
        cmbResponsable = Formularios.comboDocentes();
        campos.add(cmbResponsable);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnCrear = new JButton("Crear l\u00EDnea");
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crearLinea();
            }
        });
        sur.add(btnCrear, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        txtLinea.setToolTipText("Nombre de la l\u00EDnea, sin n\u00FAmeros");
        cmbResponsable.setToolTipText("Docente que dirige la l\u00EDnea");
    }

    @Override
    public void actualizar() {
        try {
            cmbResponsable.removeAllItems();
            ArrayList<Docente> docentes = servicioInvestigador.listarDocentes();
            for (int i = 0; i < docentes.size(); i++) {
                cmbResponsable.addItem(docentes.get(i));
            }
            if (!servicioEstructura.hayDatos()) {
                lblAviso.setText("Primero debe crear la facultad en Estructura.");
            } else if (cmbResponsable.getItemCount() == 0) {
                lblAviso.setText("No hay docentes: reg\u00EDstrelos primero en Investigadores.");
            } else {
                lblAviso.setText(" ");
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void crearLinea() {
        try {
            Validador.validarNombre(txtLinea.getText(), "nombre de la l\u00EDnea");
            servicioEstructura.crearLinea(txtLinea.getText(), (Docente) cmbResponsable.getSelectedItem());
            txtLinea.setText("");
            actualizar();
            JOptionPane.showMessageDialog(this, "L\u00EDnea creada correctamente.");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}