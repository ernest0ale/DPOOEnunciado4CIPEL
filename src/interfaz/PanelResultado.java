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
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import logica.GrupoImpacto;
import logica.Investigador;
import controladores.SistemaCipel;

public class PanelResultado extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String ARTICULO = "Art\u00EDculo";
    private static final String CAPITULO = "Cap\u00EDtulo";
    private static final String PONENCIA = "Ponencia";

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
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

    public PanelResultado(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        JPanel panelComun = new JPanel();
        panelComun.setBackground(Estilo.FONDO_PANEL);
        panelComun.setLayout(new GridLayout(4, 2, 8, 8));
        panelComun.setBorder(new EmptyBorder(8, 8, 8, 8));
        add(panelComun, BorderLayout.NORTH);

        panelComun.add(Formularios.etiqueta("Autor:"));
        cmbInvestigador = Formularios.combo("Investigador que publica el resultado");
        panelComun.add(cmbInvestigador);

        panelComun.add(Formularios.etiqueta("Tipo de resultado:"));
        cmbTipo = Formularios.combo("Tipo de resultado a registrar");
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

        panelComun.add(Formularios.etiqueta("T\u00EDtulo del resultado:"));
        txtTitulo = Formularios.campo("T\u00EDtulo del resultado");
        panelComun.add(txtTitulo);

        panelComun.add(Formularios.etiqueta("A\u00F1o de publicaci\u00F3n:"));
        txtYear = Formularios.campo("A\u00F1o de publicaci\u00F3n, entre 1900 y 2100");
        panelComun.add(txtYear);

        disposicionTipo = new CardLayout();
        panelTipo = new JPanel(disposicionTipo);
        panelTipo.setBackground(Estilo.FONDO);
        panelTipo.setBorder(new EmptyBorder(8, 0, 0, 0));
        add(panelTipo, BorderLayout.CENTER);
        panelTipo.add(crearPanelArticulo(), ARTICULO);
        panelTipo.add(crearPanelCapitulo(), CAPITULO);
        panelTipo.add(crearPanelPonencia(), PONENCIA);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Estilo.FONDO);
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        add(panelBotones, BorderLayout.SOUTH);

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

    private JPanel crearPanelArticulo() {
        JPanel fila = new JPanel(new GridLayout(4, 2, 8, 8));
        fila.setBackground(Estilo.FONDO_PANEL);
        fila.setBorder(new EmptyBorder(8, 8, 8, 8));
        fila.add(Formularios.etiqueta("N\u00FAmero de la revista:"));
        txtNumero = Formularios.campo("N\u00FAmero de la revista, entero positivo");
        fila.add(txtNumero);
        fila.add(Formularios.etiqueta("Volumen:"));
        txtVolumenArticulo = Formularios.campo("Volumen de la revista, entero positivo");
        fila.add(txtVolumenArticulo);
        fila.add(Formularios.etiqueta("P\u00E1ginas (ej. 10-20):"));
        txtPaginas = Formularios.campo("P\u00E1ginas, por ejemplo 10-20");
        fila.add(txtPaginas);
        fila.add(Formularios.etiqueta("Grupo de impacto (define el puntaje):"));
        cmbGrupo = Formularios.combo("Grupo de impacto; define el puntaje del art\u00EDculo");
        fila.add(cmbGrupo);
        return Formularios.envolver(fila);
    }

    private JPanel crearPanelCapitulo() {
        JPanel fila = new JPanel(new GridLayout(6, 2, 8, 8));
        fila.setBackground(Estilo.FONDO_PANEL);
        fila.setBorder(new EmptyBorder(8, 8, 8, 8));
        fila.add(Formularios.etiqueta("Autores (separados por ;):"));
        txtAutores = Formularios.campo("Autores separados por punto y coma (;)");
        fila.add(txtAutores);
        fila.add(Formularios.etiqueta("Editores:"));
        txtEditores = Formularios.campo("Editores del libro");
        fila.add(txtEditores);
        fila.add(Formularios.etiqueta("Editorial:"));
        txtEditorial = Formularios.campo("Editorial del libro");
        fila.add(txtEditorial);
        fila.add(Formularios.etiqueta("ISSN:"));
        txtIssn = Formularios.campo("ISSN del libro");
        fila.add(txtIssn);
        fila.add(Formularios.etiqueta("Nombre del libro:"));
        txtNombreLibro = Formularios.campo("Nombre del libro");
        fila.add(txtNombreLibro);
        fila.add(Formularios.etiqueta("Volumen del libro:"));
        txtVolumenCapitulo = Formularios.campo("Volumen del libro, entero positivo");
        fila.add(txtVolumenCapitulo);
        return Formularios.envolver(fila);
    }

    private JPanel crearPanelPonencia() {
        JPanel fila = new JPanel(new GridLayout(3, 2, 8, 8));
        fila.setBackground(Estilo.FONDO_PANEL);
        fila.setBorder(new EmptyBorder(8, 8, 8, 8));
        fila.add(Formularios.etiqueta("Lugar del evento:"));
        txtLugar = Formularios.campo("Lugar del evento");
        fila.add(txtLugar);
        fila.add(Formularios.etiqueta("Fecha (" + Validador.FORMATO_FECHA + "):"));
        txtFecha = Formularios.campo("Fecha con formato " + Validador.FORMATO_FECHA);
        fila.add(txtFecha);
        fila.add(Formularios.etiqueta("ISBN:"));
        txtIsbn = Formularios.campo("ISBN de la ponencia");
        fila.add(txtIsbn);
        return Formularios.envolver(fila);
    }

    private void cargarDatos() {
        try {
            cmbInvestigador.removeAllItems();
            for (int i = 0; i < sistema.listarInvestigadores().size(); i++) {
                cmbInvestigador.addItem(sistema.listarInvestigadores().get(i));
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
                sistema.crearArticulo(inv, titulo, year, numero, volumen,
                        txtPaginas.getText(), (GrupoImpacto) cmbGrupo.getSelectedItem());
            } else if (CAPITULO.equals(tipo)) {
                int volumen = Validador.parsearEntero(txtVolumenCapitulo.getText(), "volumen del libro");
                ArrayList<String> autores = dividirAutores(txtAutores.getText());
                validarAutores(autores);
                sistema.crearCapitulo(inv, titulo, year, autores,
                        txtEditores.getText(), txtEditorial.getText(), txtIssn.getText(),
                        txtNombreLibro.getText(), volumen);
            } else {
                LocalDate fecha = Validador.parsearFecha(txtFecha.getText(), "fecha");
                sistema.crearPonencia(inv, titulo, year, txtLugar.getText(), fecha, txtIsbn.getText());
            }
            Estilo.mostrarMensaje(this, "Resultado registrado correctamente.", "Aviso", false);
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