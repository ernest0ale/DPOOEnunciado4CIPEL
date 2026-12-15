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
import controladores.ServicioCurso;
import controladores.ServicioEstructura;
import controladores.ServicioInvestigador;
import controladores.ServicioResultado;
import logica.CategoriaCientifica;
import logica.CategoriaDocente;
import logica.CursoPosgrado;
import logica.Departamento;
import logica.Docente;
import logica.Estudiante;
import logica.Investigador;
import logica.LineaInvestigacion;
import logica.MatriculaCurso;
import logica.MatriculaMaestria;
import logica.ResultadoInvestigativo;

public class PanelListados extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String INVESTIGADORES = "Investigadores";
    private static final String RESULTADOS = "Resultados investigativos";
    private static final String DEPARTAMENTOS = "Departamentos";
    private static final String LINEAS = "L\u00EDneas de investigaci\u00F3n";
    private static final String CURSOS = "Cursos de posgrado";
    private static final String MATRICULAS_CURSO = "Matr\u00EDculas de cursos";
    private static final String MATRICULAS_MAESTRIA = "Matr\u00EDculas de la maestr\u00EDa";

    private JComboBox<String> cmbEntidad;
    private JTable tabla;
    private JLabel lblEstado;
    private JButton btnModificar;
    private JButton btnEliminar;

    private ArrayList<Object> objetos = new ArrayList<Object>();

    private ServicioInvestigador servicioInvestigador = new ServicioInvestigador();
    private ServicioResultado servicioResultado = new ServicioResultado();
    private ServicioCurso servicioCurso = new ServicioCurso();
    private ServicioEstructura servicioEstructura = new ServicioEstructura();

    public PanelListados(final Navegador navegador) {
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setLayout(new BorderLayout(0, 6));

        JPanel panelNorte = new JPanel();
        panelNorte.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        add(panelNorte, BorderLayout.NORTH);

        panelNorte.add(new JLabel("Datos a consultar:"));
        cmbEntidad = new JComboBox<String>();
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
        add(scrollPane, BorderLayout.CENTER);

        tabla = new JTable();
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane.setViewportView(tabla);

        JPanel panelSur = new JPanel();
        panelSur.setLayout(new BorderLayout(0, 6));
        add(panelSur, BorderLayout.SOUTH);

        lblEstado = Formularios.estado();
        panelSur.add(lblEstado, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(1, 4, 10, 10));
        panelSur.add(panelBotones, BorderLayout.SOUTH);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarTabla();
            }
        });
        panelBotones.add(btnActualizar);

        btnModificar = new JButton("Modificar seleccionado");
        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificar();
            }
        });
        panelBotones.add(btnModificar);

        btnEliminar = new JButton("Eliminar seleccionado");
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        panelBotones.add(btnEliminar);

        JButton btnCerrar = new JButton("Volver");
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
            ArrayList<String[]> filas = new ArrayList<String[]>();
            String[] columnas = new String[] {"Datos"};
            this.objetos = new ArrayList<Object>();
            boolean modificable = false;
            if (INVESTIGADORES.equals(entidad)) {
                columnas = cargarInvestigadores(filas);
                modificable = true;
            } else if (RESULTADOS.equals(entidad)) {
                columnas = cargarResultados(filas);
            } else if (DEPARTAMENTOS.equals(entidad)) {
                columnas = cargarDepartamentos(filas);
            } else if (LINEAS.equals(entidad)) {
                columnas = cargarLineas(filas);
            } else if (CURSOS.equals(entidad)) {
                columnas = cargarCursos(filas);
                modificable = true;
            } else if (MATRICULAS_CURSO.equals(entidad)) {
                columnas = cargarMatriculasCurso(filas);
                modificable = true;
            } else if (MATRICULAS_MAESTRIA.equals(entidad)) {
                columnas = cargarMatriculasMaestria(filas);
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
            tabla.getTableHeader().setReorderingAllowed(false);
            btnModificar.setEnabled(modificable);
            if (modificable) {
                btnModificar.setToolTipText(null);
            } else {
                btnModificar.setToolTipText("Solo disponible para Investigadores, Cursos y Matr\u00EDculas de cursos");
            }
            if (filas.isEmpty()) {
                lblEstado.setText("No hay datos registrados en esta categor\u00EDa.");
            } else {
                lblEstado.setText(filas.size() + " registro(s).");
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private String[] cargarInvestigadores(ArrayList<String[]> filas) {
        ArrayList<Investigador> lista = servicioInvestigador.listarInvestigadores();
        for (int i = 0; i < lista.size(); i++) {
            Investigador inv = lista.get(i);
            String tipo = "Estudiante";
            String catDocente = "-";
            String catCientifica = "-";
            if (inv instanceof Docente) {
                Docente d = (Docente) inv;
                tipo = "Docente";
                catDocente = d.getCategoriaDocente().name();
                catCientifica = d.getCategoriaCientifica().name();
            }
            filas.add(new String[] {tipo, inv.getNombre(), inv.getCi(), catDocente, catCientifica,
                String.valueOf(inv.calcularPuntaje())});
            this.objetos.add(inv);
        }
        return new String[] {"Tipo", "Nombre", "CI", "Categor\u00EDa docente", "Categor\u00EDa cient\u00EDfica", "Puntaje total"};
    }

    private String[] cargarResultados(ArrayList<String[]> filas) {
        ArrayList<Investigador> lista = servicioInvestigador.listarInvestigadores();
        for (int i = 0; i < lista.size(); i++) {
            Investigador inv = lista.get(i);
            for (int j = 0; j < inv.getResultados().size(); j++) {
                ResultadoInvestigativo r = inv.getResultados().get(j);
                filas.add(new String[] {inv.getNombre(), r.obtenerTipo(), r.getTitulo(),
                    String.valueOf(r.getYear()), String.valueOf(r.calcularPuntaje())});
                this.objetos.add(r);
            }
        }
        return new String[] {"Investigador", "Tipo", "T\u00EDtulo", "A\u00F1o", "Puntaje"};
    }

    private String[] cargarDepartamentos(ArrayList<String[]> filas) {
        ArrayList<Departamento> lista = servicioEstructura.listarDepartamentos();
        for (int i = 0; i < lista.size(); i++) {
            Departamento d = lista.get(i);
            filas.add(new String[] {d.getNombre(), String.valueOf(d.getDocentes().size())});
            this.objetos.add(d);
        }
        return new String[] {"Departamento", "Cantidad de docentes"};
    }

    private String[] cargarLineas(ArrayList<String[]> filas) {
        ArrayList<LineaInvestigacion> lista = servicioEstructura.listarLineas();
        for (int i = 0; i < lista.size(); i++) {
            LineaInvestigacion l = lista.get(i);
            filas.add(new String[] {l.getNombre(), l.getResponsable().getNombre(),
                String.valueOf(l.getParticipaciones().size())});
            this.objetos.add(l);
        }
        return new String[] {"L\u00EDnea", "Responsable", "Integrantes"};
    }

    private String[] cargarCursos(ArrayList<String[]> filas) {
        ArrayList<CursoPosgrado> lista = servicioCurso.listarCursos();
        for (int i = 0; i < lista.size(); i++) {
            CursoPosgrado c = lista.get(i);
            String profesor = "N/A";
            if (c.getProfesor() != null) {
                profesor = c.getProfesor().getNombre();
            }
            filas.add(new String[] {c.getTema(), c.getObjetivos(), String.valueOf(c.getCreditos()),
                profesor, String.valueOf(c.getMatriculas().size())});
            this.objetos.add(c);
        }
        return new String[] {"Tema", "Objetivos", "Cr\u00E9ditos", "Profesor", "Matr\u00EDculas"};
    }

    private String[] cargarMatriculasCurso(ArrayList<String[]> filas) {
        ArrayList<CursoPosgrado> lista = servicioCurso.listarCursos();
        for (int i = 0; i < lista.size(); i++) {
            CursoPosgrado c = lista.get(i);
            for (int j = 0; j < c.getMatriculas().size(); j++) {
                MatriculaCurso m = c.getMatriculas().get(j);
                String estado = "Sin nota";
                String nota = "-";
                if (m.estaEvaluada()) {
                    nota = String.valueOf(m.getNota());
                    estado = "Suspenso";
                    if (m.estaAprobado()) {
                        estado = "Aprobado";
                    }
                }
                filas.add(new String[] {m.getDocente().getNombre(), c.getTema(),
                    String.valueOf(m.getYear()), nota, estado});
                this.objetos.add(m);
            }
        }
        return new String[] {"Docente", "Curso", "A\u00F1o", "Nota", "Estado"};
    }

    private String[] cargarMatriculasMaestria(ArrayList<String[]> filas) {
        ArrayList<MatriculaMaestria> lista = servicioEstructura.listarMatriculasMaestria();
        for (int i = 0; i < lista.size(); i++) {
            MatriculaMaestria m = lista.get(i);
            String visto = "No";
            if (m.recibeVistoBueno()) {
                visto = "S\u00CD";
            }
            filas.add(new String[] {m.getDocente().getNombre(),
                String.valueOf(m.calcularCreditosAcumulados()), visto});
            this.objetos.add(m);
        }
        return new String[] {"Docente", "Cr\u00E9ditos acumulados", "Visto bueno"};
    }

    private Object seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= objetos.size()) {
            throw new IllegalStateException("Seleccione una fila de la tabla.");
        }
        return objetos.get(fila);
    }

    private void modificar() {
        try {
            Object obj = seleccionado();
            if (obj instanceof Docente) {
                modificarDocente((Docente) obj);
            } else if (obj instanceof Estudiante) {
                modificarEstudiante((Estudiante) obj);
            } else if (obj instanceof CursoPosgrado) {
                modificarCurso((CursoPosgrado) obj);
            } else if (obj instanceof MatriculaCurso) {
                modificarNota((MatriculaCurso) obj);
            }
            cargarTabla();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void modificarDocente(Docente d) {
        String nombre = JOptionPane.showInputDialog(this, "Nombre:", d.getNombre());
        if (nombre != null) {
            Validador.validarNombre(nombre, "nombre del investigador");
            String ci = JOptionPane.showInputDialog(this, "CI:", d.getCi());
            if (ci != null) {
                Validador.validarCi(ci);
                CategoriaDocente catDoc = (CategoriaDocente) JOptionPane.showInputDialog(
                        this, "Categor\u00EDa docente:", "Modificar docente",
                        JOptionPane.QUESTION_MESSAGE, null,
                        CategoriaDocente.values(), d.getCategoriaDocente());
                if (catDoc != null) {
                    CategoriaCientifica catCie = (CategoriaCientifica) JOptionPane.showInputDialog(
                            this, "Categor\u00EDa cient\u00EDfica:", "Modificar docente",
                            JOptionPane.QUESTION_MESSAGE, null,
                            CategoriaCientifica.values(), d.getCategoriaCientifica());
                    if (catCie != null) {
                        servicioInvestigador.modificarDocente(d, nombre, ci,
                                catDoc.name(), catCie.name());
                    }
                }
            }
        }
    }

    private void modificarEstudiante(Estudiante e) {
        String nombre = JOptionPane.showInputDialog(this, "Nombre:", e.getNombre());
        if (nombre != null) {
            Validador.validarNombre(nombre, "nombre del investigador");
            String ci = JOptionPane.showInputDialog(this, "CI:", e.getCi());
            if (ci != null) {
                Validador.validarCi(ci);
                servicioInvestigador.modificarEstudiante(e, nombre, ci);
            }
        }
    }

    private void modificarCurso(CursoPosgrado c) {
        String tema = JOptionPane.showInputDialog(this, "Tema:", c.getTema());
        if (tema != null) {
            Validador.validarNombre(tema, "nombre del curso");
            String objetivos = JOptionPane.showInputDialog(this, "Objetivos:", c.getObjetivos());
            if (objetivos != null) {
                String creditos = JOptionPane.showInputDialog(this, "Cr\u00E9ditos:", String.valueOf(c.getCreditos()));
                if (creditos != null) {
                    servicioCurso.modificarCurso(c, tema, objetivos,
                            Validador.parsearEntero(creditos, "cr\u00E9ditos"), c.getProfesor());
                }
            }
        }
    }

    private void modificarNota(MatriculaCurso m) {
        String nota = JOptionPane.showInputDialog(this, "Nota (2-5):", String.valueOf(m.getNota()));
        if (nota != null) {
            servicioCurso.emitirNota(m.getCurso().getProfesor(), m,
                    Validador.parsearEntero(nota, "nota"));
        }
    }

    private void eliminar() {
        try {
            Object obj = seleccionado();
            int respuesta = JOptionPane.showConfirmDialog(this,
                    "\u00BFDesea eliminar el registro seleccionado?", "Confirmar eliminaci\u00F3n",
                    JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                eliminarObjeto(obj);
                cargarTabla();
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void eliminarObjeto(Object obj) {
        if (obj instanceof Docente) {
            servicioInvestigador.eliminarDocente((Docente) obj);
        } else if (obj instanceof Estudiante) {
            servicioInvestigador.eliminarEstudiante((Estudiante) obj);
        } else if (obj instanceof ResultadoInvestigativo) {
            eliminarResultado((ResultadoInvestigativo) obj);
        } else if (obj instanceof Departamento) {
            servicioEstructura.eliminarDepartamento((Departamento) obj);
        } else if (obj instanceof LineaInvestigacion) {
            servicioEstructura.eliminarLinea((LineaInvestigacion) obj);
        } else if (obj instanceof CursoPosgrado) {
            servicioCurso.eliminarCurso((CursoPosgrado) obj);
        } else if (obj instanceof MatriculaCurso) {
            servicioCurso.eliminarMatricula((MatriculaCurso) obj);
        } else if (obj instanceof MatriculaMaestria) {
            servicioEstructura.eliminarMatriculaMaestria((MatriculaMaestria) obj);
        }
    }

    private void eliminarResultado(ResultadoInvestigativo r) {
        ArrayList<Investigador> lista = servicioInvestigador.listarInvestigadores();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getResultados().contains(r)) {
                servicioResultado.eliminarResultado(lista.get(i), r);
            }
        }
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