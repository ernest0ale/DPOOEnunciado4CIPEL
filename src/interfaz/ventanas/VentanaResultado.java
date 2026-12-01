package interfaz.ventanas;

import interfaz.util.ManejadorErrores;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import logica.modelo.enums.GrupoImpacto;
import logica.modelo.investigador.Investigador;
import logica.servicio.ServicioInvestigador;
import logica.servicio.ServicioResultado;
import logica.util.Validador;

public class VentanaResultado extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String ARTICULO = "Artículo";
    private static final String CAPITULO = "Capítulo";
    private static final String PONENCIA = "Ponencia";

    private JPanel contentPane;
    private JComboBox<Investigador> cmbInvestigador;
    private JComboBox<String> cmbTipo;
    private JTextField txtTitulo;
    private JTextField txtYear;
    private JPanel panelTipo;
    private CardLayout disposicionTipo;

    private JTextField txtNumero;
    private JTextField txtVolumenArticulo;
    private JTextField txtPaginas;
    private JComboBox<GrupoImpacto> cmbGrupo;

    private JTextField txtAutores;
    private JTextField txtEditores;
    private JTextField txtEditorial;
    private JTextField txtIssn;
    private JTextField txtNombreLibro;
    private JTextField txtVolumenCapitulo;

    private JTextField txtLugar;
    private JTextField txtFecha;
    private JTextField txtIsbn;

    private ServicioResultado servicioResultado = new ServicioResultado();
    private ServicioInvestigador servicioInvestigador = new ServicioInvestigador();

    public VentanaResultado() {
        setTitle("Gestión de Resultados Investigativos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 640, 480);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 10));

        JPanel panelComun = new JPanel();
        panelComun.setLayout(new GridLayout(4, 2, 8, 8));
        contentPane.add(panelComun, BorderLayout.NORTH);

        panelComun.add(new JLabel("Investigador:"));
        cmbInvestigador = new JComboBox<Investigador>();
        panelComun.add(cmbInvestigador);

        panelComun.add(new JLabel("Tipo de resultado:"));
        cmbTipo = new JComboBox<String>();
        cmbTipo.addItem(ARTICULO);
        cmbTipo.addItem(CAPITULO);
        cmbTipo.addItem(PONENCIA);
        cmbTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCampos();
            }
        });
        panelComun.add(cmbTipo);

        panelComun.add(new JLabel("Título:"));
        txtTitulo = new JTextField();
        panelComun.add(txtTitulo);

        panelComun.add(new JLabel("Año:"));
        txtYear = new JTextField();
        panelComun.add(txtYear);

        disposicionTipo = new CardLayout();
        panelTipo = new JPanel(disposicionTipo);
        panelTipo.setBorder(new EmptyBorder(8, 0, 0, 0));
        contentPane.add(panelTipo, BorderLayout.CENTER);
        panelTipo.add(crearPanelArticulo(), ARTICULO);
        panelTipo.add(crearPanelCapitulo(), CAPITULO);
        panelTipo.add(crearPanelPonencia(), PONENCIA);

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

    private JPanel crearPanelArticulo() {
        JPanel fila = new JPanel(new GridLayout(4, 2, 8, 8));
        fila.add(new JLabel("Número:"));
        txtNumero = new JTextField();
        fila.add(txtNumero);
        fila.add(new JLabel("Volumen:"));
        txtVolumenArticulo = new JTextField();
        fila.add(txtVolumenArticulo);
        fila.add(new JLabel("Páginas (ej. 10-20):"));
        txtPaginas = new JTextField();
        fila.add(txtPaginas);
        fila.add(new JLabel("Grupo de impacto:"));
        cmbGrupo = new JComboBox<GrupoImpacto>();
        fila.add(cmbGrupo);
        return envolver(fila);
    }

    private JPanel crearPanelCapitulo() {
        JPanel fila = new JPanel(new GridLayout(6, 2, 8, 8));
        fila.add(new JLabel("Autores (separados por ;):"));
        txtAutores = new JTextField();
        fila.add(txtAutores);
        fila.add(new JLabel("Editores:"));
        txtEditores = new JTextField();
        fila.add(txtEditores);
        fila.add(new JLabel("Editorial:"));
        txtEditorial = new JTextField();
        fila.add(txtEditorial);
        fila.add(new JLabel("ISSN:"));
        txtIssn = new JTextField();
        fila.add(txtIssn);
        fila.add(new JLabel("Nombre del libro:"));
        txtNombreLibro = new JTextField();
        fila.add(txtNombreLibro);
        fila.add(new JLabel("Volumen del libro:"));
        txtVolumenCapitulo = new JTextField();
        fila.add(txtVolumenCapitulo);
        return envolver(fila);
    }

    private JPanel crearPanelPonencia() {
        JPanel fila = new JPanel(new GridLayout(3, 2, 8, 8));
        fila.add(new JLabel("Lugar:"));
        txtLugar = new JTextField();
        fila.add(txtLugar);
        fila.add(new JLabel("Fecha (" + Validador.FORMATO_FECHA + "):"));
        txtFecha = new JTextField();
        fila.add(txtFecha);
        fila.add(new JLabel("ISBN:"));
        txtIsbn = new JTextField();
        fila.add(txtIsbn);
        return envolver(fila);
    }

    private JPanel envolver(JPanel formulario) {
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(formulario, BorderLayout.NORTH);
        return envoltorio;
    }

    private void cargarDatos() {
        try {
            cmbInvestigador.removeAllItems();
            for (int i = 0; i < servicioInvestigador.listarInvestigadores().size(); i++) {
                cmbInvestigador.addItem(servicioInvestigador.listarInvestigadores().get(i));
            }
            cmbGrupo.removeAllItems();
            for (int i = 0; i < GrupoImpacto.values().length; i++) {
                cmbGrupo.addItem(GrupoImpacto.values()[i]);
            }
            actualizarCampos();

        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void actualizarCampos() {
        disposicionTipo.show(panelTipo, (String) cmbTipo.getSelectedItem());
    }

    private ArrayList<String> dividirAutores(String texto) {
        ArrayList<String> autores = new ArrayList<String>();
        String[] partes = texto.split(";");
        for (int i = 0; i < partes.length; i++) {
            if (!partes[i].trim().isEmpty()) {
                autores.add(partes[i].trim());
            }
        }
        return autores;
    }

    private void limpiarCampos() {
        JTextField[] campos = {txtTitulo, txtYear, txtNumero, txtVolumenArticulo, txtPaginas, txtAutores,
            txtEditores, txtEditorial, txtIssn, txtNombreLibro, txtVolumenCapitulo, txtLugar, txtFecha, txtIsbn};
        for (int i = 0; i < campos.length; i++) {
            campos[i].setText("");
        }
    }

    private void guardar() {
        try {
            Investigador inv = (Investigador) cmbInvestigador.getSelectedItem();
            String titulo = txtTitulo.getText();
            int year = Validador.parsearEntero(txtYear.getText(), "año");
            String tipo = (String) cmbTipo.getSelectedItem();
            if (ARTICULO.equals(tipo)) {
                int numero = Validador.parsearEntero(txtNumero.getText(), "número");
                int volumen = Validador.parsearEntero(txtVolumenArticulo.getText(), "volumen");
                servicioResultado.crearArticulo(inv, titulo, year, numero, volumen,
                        txtPaginas.getText(), (GrupoImpacto) cmbGrupo.getSelectedItem());
            } else if (CAPITULO.equals(tipo)) {
                int volumen = Validador.parsearEntero(txtVolumenCapitulo.getText(), "volumen del libro");
                servicioResultado.crearCapitulo(inv, titulo, year, dividirAutores(txtAutores.getText()),
                        txtEditores.getText(), txtEditorial.getText(), txtIssn.getText(),
                        txtNombreLibro.getText(), volumen);
            } else {
                LocalDate fecha = Validador.parsearFecha(txtFecha.getText(), "fecha");
                servicioResultado.crearPonencia(inv, titulo, year, txtLugar.getText(), fecha, txtIsbn.getText());
            }
            JOptionPane.showMessageDialog(this, "Resultado registrado correctamente.");
            limpiarCampos();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }
}
