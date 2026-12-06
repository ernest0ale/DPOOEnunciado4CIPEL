package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import controladores.ServicioReportes;

public class PanelReportes extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JComboBox<Reporte> cmbReporte;
    private JComboBox<Integer> cmbYear;
    private JLabel lblTitulo;
    private JLabel lblEstado;
    private JTable tabla;

    private final Navegador navegador;

    public PanelReportes(final Navegador navegador) {
        this.navegador = navegador;
        contentPane = this;
        contentPane.setBorder(new EmptyBorder(8, 8, 8, 8));
        contentPane.setLayout(new BorderLayout(0, 6));

        JPanel panelNorte = new JPanel();
        panelNorte.setLayout(new BorderLayout(0, 4));
        contentPane.add(panelNorte, BorderLayout.NORTH);

        JPanel panelSeleccion = new JPanel();
        panelSeleccion.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelNorte.add(panelSeleccion, BorderLayout.NORTH);

        panelSeleccion.add(new JLabel("Reporte:"));
        cmbReporte = new JComboBox<Reporte>();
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

        panelSeleccion.add(new JLabel("A\u00F1o:"));
        cmbYear = new JComboBox<Integer>();
        cmbYear.setPreferredSize(new Dimension(90, 26));
        panelSeleccion.add(cmbYear);
        cargarYears();
        actualizarCampoYear();

        lblTitulo = new JLabel("Seleccione un reporte y pulse Generar.");
        lblTitulo.setFont(new Font("Dialog", Font.BOLD, 14));
        lblTitulo.setBorder(new EmptyBorder(0, 10, 0, 10));
        panelNorte.add(lblTitulo, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane();
        contentPane.add(scrollPane, BorderLayout.CENTER);

        tabla = new JTable();
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        scrollPane.setViewportView(tabla);

        JPanel panelSur = new JPanel();
        panelSur.setLayout(new BorderLayout(0, 6));
        contentPane.add(panelSur, BorderLayout.SOUTH);

        lblEstado = new JLabel(" ");
        lblEstado.setForeground(new Color(150, 60, 0));
        lblEstado.setBorder(new EmptyBorder(0, 10, 0, 10));
        panelSur.add(lblEstado, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 2, 10, 10));
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JButton btnGenerar = new JButton("Generar");
        btnGenerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generar();
            }
        });
        panelBotones.add(btnGenerar);

        JButton btnCerrar = new JButton("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.INICIO);
            }
        });
        panelBotones.add(btnCerrar);
    }

    public void seleccionarReporte(int indice) {
        if (indice >= 0 && indice < cmbReporte.getItemCount()) {
            cmbReporte.setSelectedIndex(indice);
        }
    }
    
    private void cargarYears() {
        cmbYear.removeAllItems();
        ArrayList<Integer> years = ServicioReportes.obtenerYearsExistentes();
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
            corta = filas.get(i)[columna].matches("[0-9.,]+|S\u00ED|No");
        }
        return corta;
    }
    @Override
    public String getTitulo() {
        return "Reportes";
    }

    @Override
    public void alMostrar() {
    }
}
