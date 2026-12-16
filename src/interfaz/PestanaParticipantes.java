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

import logica.Investigador;
import logica.LineaInvestigacion;
import controladores.SistemaCipel;

// Página para registrar la participación de un investigador en una línea.
public class PestanaParticipantes extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JComboBox<Investigador> cmbParticipante;
    private final JComboBox<LineaInvestigacion> cmbLinea;
    private final JTextField txtTema;
    private final JLabel lblAviso;

    public PestanaParticipantes() {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setBackground(Estilo.FONDO_PANEL);
        campos.setLayout(new GridLayout(3, 2, 8, 8));
        campos.setBorder(new EmptyBorder(10, 10, 10, 10));
        campos.add(Formularios.etiqueta("L\u00EDnea de investigaci\u00F3n:"));
        cmbLinea = Formularios.combo("L\u00EDnea de investigaci\u00F3n");
        cmbLinea.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarInvestigadoresDisponibles();
            }
        });
        campos.add(cmbLinea);

        campos.add(Formularios.etiqueta("Investigador que participa:"));
        cmbParticipante = Formularios.combo("Investigador que participa (no el responsable)");
        campos.add(cmbParticipante);

        campos.add(Formularios.etiqueta("Tema de la participaci\u00F3n:"));
        txtTema = Formularios.campo("Tema que trabaja en la l\u00EDnea");
        campos.add(txtTema);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnRegistrar = Formularios.botonPrimario("Registrar participaci\u00F3n");
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarParticipacion();
            }
        });
        sur.add(btnRegistrar, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        try {
            cmbLinea.removeAllItems();
            ArrayList<LineaInvestigacion> lineas = sistema.listarLineas();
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
            ArrayList<Investigador> investigadores = sistema.listarInvestigadores();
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
            sistema.agregarParticipacion((Investigador) cmbParticipante.getSelectedItem(),
                    (LineaInvestigacion) cmbLinea.getSelectedItem(), txtTema.getText());
            txtTema.setText("");
            actualizar();
            Estilo.mostrarMensaje(this, "Participaci\u00F3n registrada correctamente.", "Aviso", false);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}