package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controladores.SistemaCipel;

public class PanelListados extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String INVESTIGADORES = "Investigadores";
    private static final String RESULTADOS = "Resultados investigativos";
    private static final String DEPARTAMENTOS = "Departamentos";
    private static final String LINEAS = "L\u00EDneas de investigaci\u00F3n";
    private static final String CURSOS = "Cursos de posgrado";
    private static final String MATRICULAS_CURSO = "Matr\u00EDculas de cursos";
    private static final String MATRICULAS_MAESTRIA = "Matr\u00EDculas de la maestr\u00EDa";

    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private JComboBox<String> cmbEntidad;
    private JTable tabla;
    private JLabel lblEstado;
    private JButton btnModificar;
    private JButton btnEliminar;
    private ArrayList<String[]> ultimasFilas = new ArrayList<String[]>();
    private String[] ultimasColumnas = new String[] {"Datos"};
    private ArrayList<String[]> clavesFilas = new ArrayList<String[]>();

    public PanelListados(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setLayout(new BorderLayout(0, 6));

        JPanel panelNorte = new JPanel();
        panelNorte.setBackground(Estilo.FONDO);
        panelNorte.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        add(panelNorte, BorderLayout.NORTH);

        panelNorte.add(Formularios.etiqueta("Datos a consultar:"));
        cmbEntidad = Formularios.combo("Entidad a consultar");
        cmbEntidad.addItem(INVESTIGADORES);
        cmbEntidad.addItem(RESULTADOS);
        cmbEntidad.addItem(DEPARTAMENTOS);
        cmbEntidad.addItem(LINEAS);
        cmbEntidad.addItem(CURSOS);
        cmbEntidad.addItem(MATRICULAS_CURSO);
        cmbEntidad.addItem(MATRICULAS_MAESTRIA);
        cmbEntidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTabla();
            }
        });
        panelNorte.add(cmbEntidad);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().setBackground(Estilo.TABLA_FONDO);
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(Estilo.BORDE_SUAVE));
        add(scrollPane, BorderLayout.CENTER);

        tabla = new JTable();
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.aplicarEstiloTabla(tabla);
        scrollPane.setViewportView(tabla);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(Estilo.FONDO);
        panelSur.setLayout(new BorderLayout(0, 6));
        add(panelSur, BorderLayout.SOUTH);

        lblEstado = Formularios.estado();
        panelSur.add(lblEstado, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(Estilo.FONDO);
        panelBotones.setLayout(new GridLayout(1, 5, 10, 10));
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JButton btnActualizar = Formularios.botonSecundario("Actualizar");
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTabla();
            }
        });
        panelBotones.add(btnActualizar);

        btnModificar = Formularios.botonPrimario("Modificar seleccionado");
        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificar();
            }
        });
        panelBotones.add(btnModificar);

        btnEliminar = Formularios.botonPeligro("Eliminar seleccionado");
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        panelBotones.add(btnEliminar);

        JButton btnExportar = Formularios.botonSecundario("Exportar TXT");
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarListadoActual();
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

    private void cargarTabla() {
        try {
            String entidad = (String) cmbEntidad.getSelectedItem();
            ArrayList<String[]> filas = sistema.filasListado(entidad);
            String[] columnas = sistema.columnasListado(entidad);
            boolean modificable = sistema.listadoModificable(entidad);

            this.ultimasFilas = filas;
            this.ultimasColumnas = columnas;
            this.clavesFilas = new ArrayList<String[]>();
            for (int i = 0; i < filas.size(); i++) {
                clavesFilas.add(filas.get(i));
            }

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
            btnModificar.setEnabled(modificable);
            btnModificar.setToolTipText(modificable ? null
                    : "Solo disponible para Investigadores, Cursos y Matr\u00EDculas de cursos");
            lblEstado.setText(filas.isEmpty()
                    ? "No hay datos registrados en esta categor\u00EDa."
                    : filas.size() + " registro(s).");
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private int filaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= clavesFilas.size()) {
            throw new IllegalStateException("Seleccione una fila de la tabla.");
        }
        return fila;
    }

    private void modificar() {
        try {
            int fila = filaSeleccionada();
            String entidad = (String) cmbEntidad.getSelectedItem();
            String[] datos = clavesFilas.get(fila);
            if (INVESTIGADORES.equals(entidad)) {
                modificarInvestigador(datos);
            } else if (CURSOS.equals(entidad)) {
                modificarCurso(datos);
            } else if (MATRICULAS_CURSO.equals(entidad)) {
                modificarNota(datos);
            }
            cargarTabla();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void modificarInvestigador(String[] datos) {
        String tipo = datos[0];
        String nombreActual = datos[1];
        String ciActual = datos[2];
        String nombre = JOptionPane.showInputDialog(this, "Nombre:", nombreActual);
        if (nombre == null) {
            return;
        }
        Validador.validarNombre(nombre, "nombre del investigador");
        String ci = JOptionPane.showInputDialog(this, "CI:", ciActual);
        if (ci == null) {
            return;
        }
        Validador.validarCi(ci);
        if ("Docente".equals(tipo)) {
            String[] cats = {"INSTRUCTOR", "ASISTENTE", "PROFESOR_AUXILIAR", "PROFESOR_TITULAR"};
            String[] catsC = {"NINGUNA", "MASTER", "DOCTOR"};
            String catDoc = (String) JOptionPane.showInputDialog(this,
                    "Categor\u00EDa docente:", "Modificar docente",
                    JOptionPane.QUESTION_MESSAGE, null, cats, datos[3]);
            if (catDoc == null) {
                return;
            }
            String catCie = (String) JOptionPane.showInputDialog(this,
                    "Categor\u00EDa cient\u00EDfica:", "Modificar docente",
                    JOptionPane.QUESTION_MESSAGE, null, catsC, datos[4]);
            if (catCie == null) {
                return;
            }
            sistema.modificarDocentePorCi(ciActual, nombre, ci, catDoc, catCie);
        } else {
            sistema.modificarEstudiantePorCi(ciActual, nombre, ci);
        }
    }

    private void modificarCurso(String[] datos) {
        String temaActual = datos[0];
        String tema = JOptionPane.showInputDialog(this, "Tema:", temaActual);
        if (tema == null) {
            return;
        }
        Validador.validarNombre(tema, "nombre del curso");
        String objetivos = JOptionPane.showInputDialog(this, "Objetivos:", datos[1]);
        if (objetivos == null) {
            return;
        }
        String creditos = JOptionPane.showInputDialog(this, "Cr\u00E9ditos:", datos[2]);
        if (creditos == null) {
            return;
        }
        sistema.modificarCursoPorTema(temaActual, tema, objetivos,
                Validador.parsearEntero(creditos, "cr\u00E9ditos"));
    }

    private void modificarNota(String[] datos) {
        String notaActual = "Sin nota".equals(datos[3]) ? "3" : datos[3];
        String nota = JOptionPane.showInputDialog(this, "Nota (2-5):", notaActual);
        if (nota != null) {
            int year = Integer.parseInt(datos[2]);
            sistema.modificarNotaMatricula(datos[0], datos[1], year,
                    Validador.parsearEntero(nota, "nota"));
        }
    }

    private void eliminar() {
        try {
            int fila = filaSeleccionada();
            String entidad = (String) cmbEntidad.getSelectedItem();
            String[] datos = clavesFilas.get(fila);
            int respuesta = Estilo.mostrarConfirmacion(this,
                    "\u00BFDesea eliminar el registro seleccionado?", "Confirmar eliminaci\u00F3n");
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
            if (INVESTIGADORES.equals(entidad)) {
                if ("Docente".equals(datos[0])) {
                    sistema.eliminarDocentePorCi(datos[2]);
                } else {
                    sistema.eliminarEstudiantePorCi(datos[2]);
                }
            } else if (RESULTADOS.equals(entidad)) {
                sistema.eliminarResultadoDeInvestigador(datos[0], datos[2], Integer.parseInt(datos[3]));
            } else if (DEPARTAMENTOS.equals(entidad)) {
                sistema.eliminarDepartamentoPorNombre(datos[0]);
            } else if (LINEAS.equals(entidad)) {
                sistema.eliminarLineaPorNombre(datos[0]);
            } else if (CURSOS.equals(entidad)) {
                sistema.eliminarCursoPorTema(datos[0]);
            } else if (MATRICULAS_CURSO.equals(entidad)) {
                sistema.eliminarMatriculaCursoPorDatos(datos[0], datos[1], Integer.parseInt(datos[2]));
            } else {
                sistema.eliminarMatriculaMaestriaPorCi(datos[0]);
            }
            cargarTabla();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void exportarListadoActual() {
        if (ultimasFilas.isEmpty()) {
            Estilo.mostrarMensaje(this,
                    "No hay datos para exportar en este listado.",
                    "Sin datos", false);
            return;
        }
        String entidad = String.valueOf(cmbEntidad.getSelectedItem());
        String nombre = entidad.toLowerCase()
                .replace('\u00E1', 'a').replace('\u00E9', 'e').replace('\u00ED', 'i')
                .replace('\u00F3', 'o').replace('\u00FA', 'u')
                .replace('\u00F1', 'n')
                .replaceAll("[^a-z0-9]+", "_");
        ExportadorTxt.exportarTabla(this, nombre, "Listado: " + entidad,
                ultimasColumnas, ultimasFilas);
    }

    @Override
    public String getTitulo() {
        return "Consulta y gesti\u00F3n de datos";
    }

    @Override
    public void alMostrar() {
        cargarTabla();
    }
}