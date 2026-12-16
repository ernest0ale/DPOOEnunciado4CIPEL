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

import logica.Docente;
import controladores.SistemaCipel;

// Página para crear una línea de investigación con su docente responsable.
public class PestanaCrearLinea extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private final JTextField txtLinea;
    private final JComboBox<Docente> cmbResponsable;
    private final JLabel lblAviso;

    public PestanaCrearLinea() {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new BorderLayout(0, 8));

        JPanel campos = new JPanel();
        campos.setBackground(Estilo.FONDO_PANEL);
        campos.setLayout(new GridLayout(2, 2, 8, 8));
        campos.setBorder(new EmptyBorder(10, 10, 10, 10));
        campos.add(Formularios.etiqueta("Nombre de la l\u00EDnea de investigaci\u00F3n:"));
        txtLinea = Formularios.campo("Nombre de la l\u00EDnea, sin n\u00FAmeros");
        campos.add(txtLinea);
        campos.add(Formularios.etiqueta("Docente responsable de la l\u00EDnea:"));
        cmbResponsable = Formularios.comboDocentes();
        cmbResponsable.setToolTipText("Docente que dirige la l\u00EDnea");
        campos.add(cmbResponsable);
        add(Formularios.envolver(campos), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 4));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        JButton btnCrear = Formularios.botonPrimario("Crear l\u00EDnea");
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crearLinea();
            }
        });
        sur.add(btnCrear, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    @Override
    public void actualizar() {
        try {
            cmbResponsable.removeAllItems();
            ArrayList<Docente> docentes = sistema.listarDocentes();
            for (int i = 0; i < docentes.size(); i++) {
                cmbResponsable.addItem(docentes.get(i));
            }
            if (!sistema.hayDatos()) {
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
            sistema.crearLinea(txtLinea.getText(), (Docente) cmbResponsable.getSelectedItem());
            txtLinea.setText("");
            actualizar();
            Estilo.mostrarMensaje(this, "L\u00EDnea creada correctamente.", "Aviso", false);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}