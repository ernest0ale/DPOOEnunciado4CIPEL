package interfaz.ventanas;

import interfaz.util.ManejadorErrores;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import logica.excepciones.ValidacionException;
import logica.modelo.enums.CategoriaCientifica;
import logica.modelo.enums.CategoriaDocente;
import logica.modelo.estructura.Departamento;
import logica.modelo.investigador.Docente;
import logica.modelo.investigador.Estudiante;
import logica.servicio.ServicioEstructura;
import logica.servicio.ServicioInvestigador;

public class VentanaInvestigador extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JComboBox<String> cmbTipo;
    private JTextField txtNombre;
    private JTextField txtCi;
    private JComboBox<CategoriaDocente> cmbCategoriaDocente;
    private JComboBox<CategoriaCientifica> cmbCategoriaCientifica;
    private JComboBox<Departamento> cmbDepartamento;

    private ServicioInvestigador servicioInvestigador = new ServicioInvestigador();
    private ServicioEstructura servicioEstructura = new ServicioEstructura();

    public VentanaInvestigador() {
        setTitle("Gestión de Investigadores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 520, 360);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 10));

        JPanel panelCampos = new JPanel();
        panelCampos.setLayout(new GridLayout(6, 2, 8, 8));
        contentPane.add(panelCampos, BorderLayout.CENTER);

        panelCampos.add(new JLabel("Tipo:"));
        cmbTipo = new JComboBox<String>();
        cmbTipo.addItem("Docente");
        cmbTipo.addItem("Estudiante");
        cmbTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCampos();
            }
        });
        panelCampos.add(cmbTipo);

        panelCampos.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("CI:"));
        txtCi = new JTextField();
        ((AbstractDocument) txtCi.getDocument()).setDocumentFilter(new FiltroCi());
        txtCi.setToolTipText("11 dígitos numéricos");
        panelCampos.add(txtCi);

        panelCampos.add(new JLabel("Categoría docente:"));
        cmbCategoriaDocente = new JComboBox<CategoriaDocente>();
        panelCampos.add(cmbCategoriaDocente);

        panelCampos.add(new JLabel("Categoría científica:"));
        cmbCategoriaCientifica = new JComboBox<CategoriaCientifica>();
        panelCampos.add(cmbCategoriaCientifica);

        panelCampos.add(new JLabel("Departamento:"));
        cmbDepartamento = new JComboBox<Departamento>();
        panelCampos.add(cmbDepartamento);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        contentPane.add(panelBotones, BorderLayout.SOUTH);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        panelBotones.add(btnGuardar);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        panelBotones.add(btnCerrar);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                cargarDatos();
            }
        });
        setLocationRelativeTo(null);
    }

    private void cargarDatos() {
        try {
            cmbCategoriaDocente.removeAllItems();
            for (int i = 0; i < CategoriaDocente.values().length; i++) {
                cmbCategoriaDocente.addItem(CategoriaDocente.values()[i]);
            }
            cmbCategoriaCientifica.removeAllItems();
            for (int i = 0; i < CategoriaCientifica.values().length; i++) {
                cmbCategoriaCientifica.addItem(CategoriaCientifica.values()[i]);
            }
            cmbDepartamento.removeAllItems();
            for (int i = 0; i < servicioEstructura.listarDepartamentos().size(); i++) {
                cmbDepartamento.addItem(servicioEstructura.listarDepartamentos().get(i));
            }
            actualizarCampos();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void actualizarCampos() {
        boolean esDocente = "Docente".equals(cmbTipo.getSelectedItem());
        cmbCategoriaDocente.setEnabled(esDocente);
        cmbCategoriaCientifica.setEnabled(esDocente);
        cmbDepartamento.setEnabled(esDocente);
    }

    private void guardar() {
        try {
            String nombre = txtNombre.getText();
            String ci = txtCi.getText();
            if (ci == null || ci.trim().length() != 11) {
                throw new ValidacionException("El CI debe tener exactamente 11 dígitos numéricos.");
            }
            if ("Docente".equals(cmbTipo.getSelectedItem())) {
                Departamento dep = (Departamento) cmbDepartamento.getSelectedItem();
                Docente docente = servicioInvestigador.crearDocente(
                        nombre, ci,
                        ((CategoriaDocente) cmbCategoriaDocente.getSelectedItem()).name(),
                        ((CategoriaCientifica) cmbCategoriaCientifica.getSelectedItem()).name(),
                        dep);
                JOptionPane.showMessageDialog(this, "Docente registrado: " + docente);
            } else {
                Estudiante estudiante = servicioInvestigador.crearEstudiante(nombre, ci);
                JOptionPane.showMessageDialog(this, "Estudiante registrado: " + estudiante);
            }
            txtNombre.setText("");
            txtCi.setText("");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private static class FiltroCi extends DocumentFilter {

        private static final int MAX = 11;

        @Override
        public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                throws BadLocationException {
            reemplazar(fb, offset, 0, texto, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String texto, AttributeSet attr)
                throws BadLocationException {
            reemplazar(fb, offset, length, texto, attr);
        }

        private void reemplazar(FilterBypass fb, int offset, int length, String texto, AttributeSet attr)
                throws BadLocationException {
            if (texto != null) {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String resultado = actual.substring(0, offset)
                        + texto
                        + actual.substring(offset + length);
                if (resultado.length() <= MAX && soloDigitos(texto)) {
                    fb.replace(offset, length, texto, attr);
                }
            }
        }

        private boolean soloDigitos(String texto) {
            boolean valido = true;
            for (int i = 0; i < texto.length() && valido; i++) {
                if (!Character.isDigit(texto.charAt(i))) {
                    valido = false;
                }
            }
            return valido;
        }
    }
}