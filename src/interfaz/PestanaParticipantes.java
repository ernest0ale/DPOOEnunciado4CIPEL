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
import logica.Investigador;
import logica.LineaInvestigacion;

// Pestaña para registrar la participación de un investigador en una línea
public class PestanaParticipantes extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Investigador> cmbParticipante;
    private final JComboBox<LineaInvestigacion> cmbLinea;
    private final JTextField txtTema;
    private final JLabel lblAviso;

    private final ServicioEstructura servicioEstructura = new ServicioEstructura();
    private final ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    public PestanaParticipantes() {
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setLayout(new GridLayout(3, 2, 8, 8));
        campos.add(new JLabel("L\u00EDnea de investigaci\u00F3n:"));
        cmbLinea = new JComboBox<LineaInvestigacion>();
        cmbLinea.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarInvestigadoresDisponibles();
            }
        });
        campos.add(cmbLinea);
        
        campos.add(new JLabel("Investigador que participa:"));
        cmbParticipante = new JComboBox<Investigador>();
        campos.add(cmbParticipante);
        
        campos.add(new JLabel("Tema de la participaci\u00F3n:"));
        txtTema = new JTextField();
        campos.add(txtTema);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnRegistrar = new JButton("Registrar participaci\u00F3n");
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarParticipacion();
            }
        });
        sur.add(btnRegistrar, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        cmbLinea.setToolTipText("L\u00EDnea de investigaci\u00F3n");
        cmbParticipante.setToolTipText("Investigador que participa (no el responsable)");
        txtTema.setToolTipText("Tema que trabaja en la l\u00EDnea");
    }

    @Override
    public void actualizar() {
        try {
            cmbLinea.removeAllItems();
            ArrayList<LineaInvestigacion> lineas = servicioEstructura.listarLineas();
            for (int i = 0; i < lineas.size(); i++) {
                cmbLinea.addItem(lineas.get(i));
            }
            cargarInvestigadoresDisponibles();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void cargarInvestigadoresDisponibles() {
        try {
            cmbParticipante.removeAllItems();
            LineaInvestigacion linea = (LineaInvestigacion) cmbLinea.getSelectedItem();
            ArrayList<Investigador> investigadores = servicioInvestigador.listarInvestigadores();
            for (int i = 0; i < investigadores.size(); i++) {
                Investigador inv = investigadores.get(i);
                boolean esResponsable = false;
                if (linea != null && linea.getResponsable() != null) {
                    esResponsable = linea.getResponsable().equals(inv);
                }
                if (!esResponsable) {
                    cmbParticipante.addItem(inv);
                }
            }
            if (cmbParticipante.getItemCount() == 0 || cmbLinea.getItemCount() == 0) {
                lblAviso.setText("Hacen falta al menos un investigador disponible y una l\u00EDnea registrada.");
            } else {
                lblAviso.setText(" ");
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void registrarParticipacion() {
        try {
            Validador.validarNombre(txtTema.getText(), "tema de la participaci\u00F3n");
            servicioEstructura.agregarParticipacion((Investigador) cmbParticipante.getSelectedItem(),
                    (LineaInvestigacion) cmbLinea.getSelectedItem(), txtTema.getText());
            txtTema.setText("");
            actualizar();
            JOptionPane.showMessageDialog(this, "Participaci\u00F3n registrada correctamente.");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}