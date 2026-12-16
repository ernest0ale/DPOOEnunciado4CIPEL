package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import logica.CategoriaCientifica;
import logica.CategoriaDocente;
import logica.Departamento;
import logica.Docente;
import logica.Estudiante;
import controladores.SistemaCipel;

public class PanelInvestigador extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String DOCENTE = "Docente";
    private static final String ESTUDIANTE = "Estudiante";

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private CardLayout disposicionTipo;
    private JPanel panelTipo;
    private JLabel lblAviso;
    private JComboBox<String> cmbTipo;
    private JTextField txtNombre;
    private JTextField txtCi;
    private JComboBox<CategoriaDocente> cmbCategoriaDocente;
    private JComboBox<CategoriaCientifica> cmbCategoriaCientifica;
    private JComboBox<Departamento> cmbDepartamento;

    public PanelInvestigador(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        JPanel panelCampos = new JPanel();
        panelCampos.setBackground(Estilo.FONDO_PANEL);
        panelCampos.setLayout(new GridLayout(3, 2, 8, 8));
        panelCampos.setBorder(new EmptyBorder(8, 8, 8, 8));

        panelCampos.add(Formularios.etiqueta("Tipo de investigador:"));
        cmbTipo = Formularios.combo("Elija Docente o Estudiante");
        cmbTipo.addItem(DOCENTE);
        cmbTipo.addItem(ESTUDIANTE);
        cmbTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCampos();
            }
        });
        panelCampos.add(cmbTipo);

        panelCampos.add(Formularios.etiqueta("Nombre y apellidos:"));
        txtNombre = Formularios.campo("Nombre y apellidos, sin n\u00FAmeros");
        panelCampos.add(txtNombre);

        panelCampos.add(Formularios.etiqueta("Carnet de identidad:"));
        txtCi = Formularios.campo("11 d\u00EDgitos num\u00E9ricos");
        ((AbstractDocument) txtCi.getDocument()).setDocumentFilter(new FiltroCi());
        panelCampos.add(txtCi);

        JPanel camposDocente = new JPanel();
        camposDocente.setBackground(Estilo.FONDO_PANEL);
        camposDocente.setLayout(new GridLayout(3, 2, 8, 8));
        camposDocente.setBorder(new EmptyBorder(8, 8, 8, 8));
        camposDocente.add(Formularios.etiqueta("Categor\u00EDa docente:"));
        cmbCategoriaDocente = Formularios.combo("Categor\u00EDa docente del profesor");
        camposDocente.add(cmbCategoriaDocente);
        camposDocente.add(Formularios.etiqueta("Categor\u00EDa cient\u00EDfica:"));
        cmbCategoriaCientifica = Formularios.combo("Solo los Doctor pueden impartir cursos de posgrado");
        camposDocente.add(cmbCategoriaCientifica);
        camposDocente.add(Formularios.etiqueta("Departamento al que pertenece:"));
        cmbDepartamento = Formularios.combo("Departamento al que pertenece el docente");
        camposDocente.add(cmbDepartamento);

        disposicionTipo = new CardLayout();
        panelTipo = new JPanel(disposicionTipo);
        panelTipo.setBackground(Estilo.FONDO);
        panelTipo.setBorder(new EmptyBorder(8, 0, 0, 0));
        panelTipo.add(Formularios.envolver(camposDocente), DOCENTE);
        JPanel notaEstudiante = new JPanel();
        notaEstudiante.setBackground(Estilo.FONDO);
        notaEstudiante.setLayout(new BorderLayout());
        panelTipo.add(notaEstudiante, ESTUDIANTE);

        JPanel centro = new JPanel();
        centro.setBackground(Estilo.FONDO);
        centro.setLayout(new BorderLayout(0, 0));
        centro.add(panelCampos, BorderLayout.NORTH);
        centro.add(panelTipo, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Estilo.FONDO);
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        JPanel sur = new JPanel();
        sur.setBackground(Estilo.FONDO);
        sur.setLayout(new BorderLayout(0, 6));
        lblAviso = Formularios.aviso();
        sur.add(lblAviso, BorderLayout.NORTH);
        sur.add(panelBotones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        JButton btnGuardar = Formularios.botonPrimario("Guardar");
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        panelBotones.add(btnGuardar);

        JButton btnCerrar = Formularios.botonSecundario("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.inicio);
            }
        });
        panelBotones.add(btnCerrar);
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
            for (int i = 0; i < sistema.listarDepartamentos().size(); i++) {
                cmbDepartamento.addItem(sistema.listarDepartamentos().get(i));
            }
            actualizarCampos();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void actualizarCampos() {
        String tipo = (String) cmbTipo.getSelectedItem();
        disposicionTipo.show(panelTipo, tipo);
        if (DOCENTE.equals(tipo) && cmbDepartamento.getItemCount() == 0) {
            lblAviso.setText("Antes de registrar un docente debe existir al menos un departamento (en Estructura).");
        } else {
            lblAviso.setText(" ");
        }
    }

    private void guardar() {
        try {
            String nombre = txtNombre.getText();
            Validador.validarNombre(nombre, "nombre del investigador");
            String ci = txtCi.getText();
            Validador.validarCi(ci);
            if (DOCENTE.equals(cmbTipo.getSelectedItem())) {
                Departamento dep = (Departamento) cmbDepartamento.getSelectedItem();
                Docente docente = sistema.crearDocente(
                        nombre, ci,
                        ((CategoriaDocente) cmbCategoriaDocente.getSelectedItem()).name(),
                        ((CategoriaCientifica) cmbCategoriaCientifica.getSelectedItem()).name(),
                        dep);
                Estilo.mostrarMensaje(this, "Docente registrado: " + docente, "Aviso", false);
            } else {
                Estudiante estudiante = sistema.crearEstudiante(nombre, ci);
                Estilo.mostrarMensaje(this, "Estudiante registrado: " + estudiante, "Aviso", false);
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
                String resultado = actual.substring(0, offset) + texto + actual.substring(offset + length);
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

    @Override
    public String getTitulo() {
        return "Gesti\u00F3n de Investigadores";
    }

    @Override
    public void alMostrar() {
        cargarDatos();
    }
}