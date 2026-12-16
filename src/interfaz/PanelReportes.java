package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controladores.SistemaCipel;

public class PanelReportes extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private JComboBox<Reporte> cmbReporte;
    private JComboBox<Integer> cmbYear;
    private JLabel lblTitulo;
    private JLabel lblEstado;
    private JTable tabla;

    private String[] ultimasColumnas = new String[0];
    private ArrayList<String[]> ultimasFilas = new ArrayList<String[]>();
    private String ultimoTitulo = "";

    public PanelReportes(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setLayout(new BorderLayout(0, 6));

        JPanel panelNorte = new JPanel();
        panelNorte.setBackground(Estilo.FONDO);
        panelNorte.setLayout(new BorderLayout(0, 4));
        add(panelNorte, BorderLayout.NORTH);

        JPanel panelSeleccion = new JPanel();
        panelSeleccion.setBackground(Estilo.FONDO);
        panelSeleccion.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelNorte.add(panelSeleccion, BorderLayout.NORTH);

        panelSeleccion.add(Formularios.etiqueta("Reporte:"));
        cmbReporte = Formularios.combo("Reporte a generar");
        cmbReporte.setPreferredSize(new Dimension(480, 26));
        cmbReporte.addItem(new ReporteActividadDepartamento());
        cmbReporte.addItem(new ReporteRankingInvestigadores());
        cmbReporte.addItem(new ReporteAvanceMaestria());
        cmbReporte.addItem(new ReporteRendimientoCurso());
        cmbReporte.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCampoYear();
            }
        });
        panelSeleccion.add(cmbReporte);

        panelSeleccion.add(Formularios.etiqueta("A\u00F1o:"));
        cmbYear = Formularios.combo("A\u00F1o del reporte");
        cmbYear.setPreferredSize(new Dimension(90, 26));
        panelSeleccion.add(cmbYear);
        cargarYears();
        actualizarCampoYear();

        lblTitulo = new JLabel("Seleccione un reporte y pulse Generar.");
        lblTitulo.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
        lblTitulo.setForeground(Estilo.TEXTO);
        lblTitulo.setBorder(new EmptyBorder(0, 10, 0, 10));
        panelNorte.add(lblTitulo, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().setBackground(Estilo.TABLA_FONDO);
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        add(scrollPane, BorderLayout.CENTER);

        tabla = new JTable();
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        Estilo.aplicarEstiloTabla(tabla);
        scrollPane.setViewportView(tabla);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(Estilo.FONDO);
        panelSur.setLayout(new BorderLayout(0, 6));
        add(panelSur, BorderLayout.SOUTH);

        lblEstado = Formularios.estado();
        lblEstado.setForeground(Estilo.AVISO);
        panelSur.add(lblEstado, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Estilo.FONDO);
        panelBotones.setLayout(new GridLayout(1, 3, 10, 10));
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JButton btnGenerar = Formularios.botonPrimario("Generar");
        btnGenerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generar();
            }
        });
        panelBotones.add(btnGenerar);

        JButton btnExportar = Formularios.botonSecundario("Exportar TXT");
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarReporteActual();
            }
        });
        panelBotones.add(btnExportar);

        JButton btnCerrar = Formularios.botonSecundario("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.inicio);
            }
        });
        panelBotones.add(btnCerrar);
    }

    private void cargarYears() {
        cmbYear.removeAllItems();
        ArrayList<Integer> years = SistemaCipel.getInstancia().obtenerYearsExistentes();
        for (int i = 0; i < years.size(); i++) {
            cmbYear.addItem(years.get(i));
        }
        if (cmbYear.getItemCount() > 0) {
            cmbYear.setSelectedIndex(cmbYear.getItemCount() - 1);
        }
    }

    private void actualizarCampoYear() {
        try {
            Reporte reporte = (Reporte) cmbReporte.getSelectedItem();
            cmbYear.setEnabled(reporte != null && reporte.requiereYear() && cmbYear.getItemCount() > 0);
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void generar() {
        try {
            Reporte reporte = (Reporte) cmbReporte.getSelectedItem();
            if (reporte.requiereYear() && cmbYear.getSelectedItem() == null) {
                lblEstado.setText("No hay a\u00F1os con datos registrados para generar este reporte.");
            } else {
                int year = 0;
                if (reporte.requiereYear()) {
                    year = (Integer) cmbYear.getSelectedItem();
                }
                ArrayList<String[]> filas = reporte.generar(year);
                mostrarTabla(reporte.getColumnas(), filas);
                lblTitulo.setText(reporte.getTitulo(year));
                if (filas.isEmpty() && reporte.requiereYear()) {
                    lblEstado.setText("No hubo actividad registrada en el a\u00F1o " + year + ".");
                } else if (filas.isEmpty()) {
                    lblEstado.setText("No hay datos para mostrar con los criterios seleccionados.");
                } else {
                    lblEstado.setText(filas.size() + " fila(s) en el reporte.");
                }
                this.ultimasColumnas = reporte.getColumnas();
                this.ultimasFilas = filas;
                this.ultimoTitulo = reporte.getTitulo(year);
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void mostrarTabla(String[] columnas, ArrayList<String[]> filas) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (int i = 0; i < filas.size(); i++) {
            modelo.addRow(filas.get(i));
        }
        tabla.setModel(modelo);
        Estilo.aplicarEstiloTabla(tabla);
        tabla.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            if (esColumnaCorta(i, filas)) {
                tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);
            }
        }
    }

    private boolean esColumnaCorta(int columna, ArrayList<String[]> filas) {
        boolean corta = true;
        for (int i = 0; i < filas.size() && corta; i++) {
            corta = filas.get(i)[columna].matches("[0-9.,]+|S\u00CD|No");
        }
        return corta;
    }

    private void exportarReporteActual() {
        if (ultimasFilas.isEmpty()) {
            Estilo.mostrarMensaje(this,
                    "Genere primero un reporte con datos antes de exportarlo.",
                    "Sin datos", false);
            return;
        }
        Reporte rep = (Reporte) cmbReporte.getSelectedItem();
        String archivoSugerido;
        if (rep instanceof ReporteRendimientoCurso) {
            archivoSugerido = "rendimientoCurso";
        } else if (rep instanceof ReporteActividadDepartamento) {
            archivoSugerido = "actividadDepartamento";
        } else if (rep instanceof ReporteRankingInvestigadores) {
            archivoSugerido = "rankingInvestigadores";
        } else if (rep instanceof ReporteAvanceMaestria) {
            archivoSugerido = "avanceMaestria";
        } else {
            archivoSugerido = "reporte";
        }
        ExportadorTxt.exportarTabla(this, archivoSugerido,
                ultimoTitulo, ultimasColumnas, ultimasFilas);
    }

    @Override
    public String getTitulo() {
        return "Reportes";
    }

    @Override
    public void alMostrar() {
    }
}