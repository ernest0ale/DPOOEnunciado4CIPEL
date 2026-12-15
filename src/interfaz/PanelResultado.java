package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import controladores.ServicioInvestigador;
import controladores.ServicioResultado;
import logica.GrupoImpacto;
import logica.Investigador;

public class PanelResultado extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String ARTICULO = "Art\u00EDculo";
    private static final String CAPITULO = "Cap\u00EDtulo";
    private static final String PONENCIA = "Ponencia";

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

    public PanelResultado(final Navegador navegador) {
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        JPanel panelComun = new JPanel();
        panelComun.setLayout(new GridLayout(4, 2, 8, 8));
        add(panelComun, BorderLayout.NORTH);

        panelComun.add(new JLabel("Autor:"));
        cmbInvestigador = new JComboBox<Investigador>();
        cmbInvestigador.setToolTipText("Investigador que publica el resultado");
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

        panelComun.add(new JLabel("T\u00EDtulo del resultado:"));
        txtTitulo = new JTextField();
        txtTitulo.setToolTipText("T\u00EDtulo del resultado");
        panelComun.add(txtTitulo);

        panelComun.add(new JLabel("A\u00F1o de publicaci\u00F3n:"));
        txtYear = new JTextField();
        txtYear.setToolTipText("A\u00F1o de publicaci\u00F3n, entre 1900 y 2100");
        panelComun.add(txtYear);

        disposicionTipo = new CardLayout();
        panelTipo = new JPanel(disposicionTipo);
        panelTipo.setBorder(new EmptyBorder(8, 0, 0, 0));
        add(panelTipo, BorderLayout.CENTER);
        panelTipo.add(crearPanelArticulo(), ARTICULO);
        panelTipo.add(crearPanelCapitulo(), CAPITULO);
        panelTipo.add(crearPanelPonencia(), PONENCIA);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        add(panelBotones, BorderLayout.SOUTH);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        panelBotones.add(btnGuardar);

        JButton btnCerrar = new JButton("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.datosManuales);
            }
        });
        panelBotones.add(btnCerrar);
    }

    private JPanel crearPanelArticulo() {
        JPanel fila = new JPanel(new GridLayout(4, 2, 8, 8));
        fila.add(new JLabel("N\u00FAmero de la revista:"));
        txtNumero = new JTextField();
        txtNumero.setToolTipText("N\u00FAmero de la revista, entero positivo");
        fila.add(txtNumero);
        fila.add(new JLabel("Volumen:"));
        txtVolumenArticulo = new JTextField();
        txtVolumenArticulo.setToolTipText("Volumen de la revista, entero positivo");
        fila.add(txtVolumenArticulo);
        fila.add(new JLabel("P\u00E1ginas (ej. 10-20):"));
        txtPaginas = new JTextField();
        txtPaginas.setToolTipText("P\u00E1ginas, por ejemplo 10-20");
        fila.add(txtPaginas);
        fila.add(new JLabel("Grupo de impacto (define el puntaje):"));
        cmbGrupo = new JComboBox<GrupoImpacto>();
        cmbGrupo.setToolTipText("Grupo de impacto; define el puntaje del art\u00EDculo");
        fila.add(cmbGrupo);
        return Formularios.envolver(fila);
    }

    private JPanel crearPanelCapitulo() {
        JPanel fila = new JPanel(new GridLayout(6, 2, 8, 8));
        fila.add(new JLabel("Autores (separados por ;):"));
        txtAutores = new JTextField();
        txtAutores.setToolTipText("Autores separados por punto y coma (;)");
        fila.add(txtAutores);
        fila.add(new JLabel("Editores:"));
        txtEditores = new JTextField();
        txtEditores.setToolTipText("Editores del libro");
        fila.add(txtEditores);
        fila.add(new JLabel("Editorial:"));
        txtEditorial = new JTextField();
        txtEditorial.setToolTipText("Editorial del libro");
        fila.add(txtEditorial);
        fila.add(new JLabel("ISSN:"));
        txtIssn = new JTextField();
        txtIssn.setToolTipText("ISSN del libro");
        fila.add(txtIssn);
        fila.add(new JLabel("Nombre del libro:"));
        txtNombreLibro = new JTextField();
        txtNombreLibro.setToolTipText("Nombre del libro");
        fila.add(txtNombreLibro);
        fila.add(new JLabel("Volumen del libro:"));
        txtVolumenCapitulo = new JTextField();
        txtVolumenCapitulo.setToolTipText("Volumen del libro, entero positivo");
        fila.add(txtVolumenCapitulo);
        return Formularios.envolver(fila);
    }

    private JPanel crearPanelPonencia() {
        JPanel fila = new JPanel(new GridLayout(3, 2, 8, 8));
        fila.add(new JLabel("Lugar del evento:"));
        txtLugar = new JTextField();
        txtLugar.setToolTipText("Lugar del evento");
        fila.add(txtLugar);
        fila.add(new JLabel("Fecha (" + Validador.FORMATO_FECHA + "):"));
        txtFecha = new JTextField();
        txtFecha.setToolTipText("Fecha con formato " + Validador.FORMATO_FECHA);
        fila.add(txtFecha);
        fila.add(new JLabel("ISBN:"));
        txtIsbn = new JTextField();
        txtIsbn.setToolTipText("ISBN de la ponencia");
        fila.add(txtIsbn);
        return Formularios.envolver(fila);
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

    private void validarAutores(ArrayList<String> autores) {
        for (int i = 0; i < autores.size(); i++) {
            Validador.validarNombre(autores.get(i), "nombre del autor");
        }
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
            int year = Validador.parsearEntero(txtYear.getText(), "a\u00F1o");
            String tipo = (String) cmbTipo.getSelectedItem();
            if (ARTICULO.equals(tipo)) {
                int numero = Validador.parsearEntero(txtNumero.getText(), "n\u00FAmero");
                int volumen = Validador.parsearEntero(txtVolumenArticulo.getText(), "volumen");
                servicioResultado.crearArticulo(inv, titulo, year, numero, volumen,
                        txtPaginas.getText(), (GrupoImpacto) cmbGrupo.getSelectedItem());
            } else if (CAPITULO.equals(tipo)) {
                int volumen = Validador.parsearEntero(txtVolumenCapitulo.getText(), "volumen del libro");
                ArrayList<String> autores = dividirAutores(txtAutores.getText());
                validarAutores(autores);
                servicioResultado.crearCapitulo(inv, titulo, year, autores,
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

    @Override
    public String getTitulo() {
        return "Gesti\u00F3n de Resultados Investigativos";
    }

    @Override
    public void alMostrar() {
        cargarDatos();
    }
}