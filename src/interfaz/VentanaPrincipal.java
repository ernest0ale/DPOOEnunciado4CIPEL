package interfaz;

import controladores.SistemaCipel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class VentanaPrincipal extends JFrame implements Navegador {

    private static final long serialVersionUID = 1L;
    private static final String TITULO = "CIPEL - Control de Actividad Investigativa";

    private final JPanel contenido;

    public VentanaPrincipal() {
        setTitle(TITULO);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1040, 700);
        setMinimumSize(new Dimension(920, 600));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        setJMenuBar(crearMenu());
        contenido = new JPanel();
        contenido.setLayout(new BorderLayout());
        contenido.setBackground(Estilo.FONDO);
        setContentPane(contenido);
        setLocationRelativeTo(null);
        mostrar(inicio);
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(Estilo.MENU);
        barra.setBorder(new EmptyBorder(4, 6, 4, 6));

        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setFont(Estilo.fuenteMenu());
        menuArchivo.setForeground(Estilo.MENU_TEXTO);

        JMenuItem itemExportar = new JMenuItem("Exportar datos...");
        itemExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ExportadorTxt.exportarArchivoDatos(VentanaPrincipal.this);
            }
        });
        menuArchivo.add(itemExportar);

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        });
        menuArchivo.add(itemSalir);
        barra.add(menuArchivo);

        JMenu menuVer = new JMenu("Ver");
        menuVer.setFont(Estilo.fuenteMenu());
        menuVer.setForeground(Estilo.MENU_TEXTO);
        JMenuItem itemDatos = new JMenuItem("Datos");
        itemDatos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(listados, "los datos");
            }
        });
        menuVer.add(itemDatos);
        JMenuItem itemReportes = new JMenuItem("Reportes");
        itemReportes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(reportes, "los reportes");
            }
        });
        menuVer.add(itemReportes);
        barra.add(menuVer);

        JMenu menuDatos = new JMenu("Datos");
        menuDatos.setFont(Estilo.fuenteMenu());
        menuDatos.setForeground(Estilo.MENU_TEXTO);
        menuDatos.add(crearItem("Estructura", estructura));
        menuDatos.add(crearItem("Investigadores", investigador));
        menuDatos.add(crearItem("L\u00EDneas", linea));
        menuDatos.add(crearItem("Resultados", resultado));
        menuDatos.add(crearItem("Cursos", curso));
        barra.add(menuDatos);

        JMenu menuAyuda = new JMenu("Ayuda");
        menuAyuda.setFont(Estilo.fuenteMenu());
        menuAyuda.setForeground(Estilo.MENU_TEXTO);
        JMenuItem itemAyuda = new JMenuItem("Ayuda y Cr\u00E9ditos");
        itemAyuda.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrar(ayuda);
            }
        });
        menuAyuda.add(itemAyuda);
        barra.add(menuAyuda);

        return barra;
    }

    private JMenuItem crearItem(String texto, final String pantalla) {
        JMenuItem item = new JMenuItem(texto);
        item.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (SistemaCipel.getInstancia().hayDatos()) {
                    mostrar(pantalla);
                } else {
                    Estilo.mostrarMensaje(VentanaPrincipal.this,
                            "Debe iniciar los datos (manual o autom\u00E1ticamente) antes de consultar.",
                            "Sin datos", false);
                }
            }
        });
        return item;
    }

    private void abrirSiHayDatos(String pantalla, String consulta) {
        if (SistemaCipel.getInstancia().hayDatos()) {
            mostrar(pantalla);
        } else {
            Estilo.mostrarMensaje(this,
                    "Debe iniciar los datos (manual o autom\u00E1ticamente) antes de consultar " + consulta + ".",
                    "Sin datos", false);
        }
    }

    @Override
    public void mostrar(String pantalla) {
        try {
            JPanel panel = crearPantalla(pantalla);
            Pantalla datos = (Pantalla) panel;
            contenido.removeAll();
            contenido.add(armarMarco(panel, datos.getTitulo(), margenLateral(pantalla)),
                    BorderLayout.CENTER);
            if (datos.getTitulo().isEmpty()) {
                setTitle(TITULO);
            } else {
                setTitle(TITULO + " - " + datos.getTitulo());
            }
            contenido.revalidate();
            contenido.repaint();
            datos.alMostrar();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    public void cargarDatosGuardados() {
        try {
            SistemaCipel.getInstancia().cargar();
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    @Override
    public void salir() {
        int respuesta = Estilo.mostrarConfirmacion(this,
                "\u00BFDesea cerrar el programa?", "Salir");
        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    @Override
    public JFrame getVentana() {
        return this;
    }

    private JPanel crearPantalla(String pantalla) {
        JPanel panel = null;
        if (inicio.equals(pantalla)) {
            panel = new PanelInicio(this);
        } else if (datosManuales.equals(pantalla)) {
            panel = new PanelDatosManuales(this);
        } else if (estructura.equals(pantalla)) {
            panel = new PanelEstructura(this);
        } else if (investigador.equals(pantalla)) {
            panel = new PanelInvestigador(this);
        } else if (linea.equals(pantalla)) {
            panel = new PanelLinea(this);
        } else if (curso.equals(pantalla)) {
            panel = new PanelCurso(this);
        } else if (resultado.equals(pantalla)) {
            panel = new PanelResultado(this);
        } else if (listados.equals(pantalla)) {
            panel = new PanelListados(this);
        } else if (reportes.equals(pantalla)) {
            panel = new PanelReportes(this);
        } else if (ayuda.equals(pantalla)) {
            panel = new PanelAyuda(this);
        } else {
            throw new IllegalArgumentException("Pantalla desconocida: " + pantalla);
        }
        return panel;
    }

    private int margenLateral(String pantalla) {
        int margen = 0;
        if (datosManuales.equals(pantalla)) {
            margen = 180;
        } else if (estructura.equals(pantalla) || investigador.equals(pantalla) || linea.equals(pantalla)
                || curso.equals(pantalla) || resultado.equals(pantalla)) {
            margen = 120;
        }
        return margen;
    }

    private JPanel armarMarco(JPanel panel, String titulo, int margen) {
        JPanel marco = new JPanel();
        marco.setLayout(new BorderLayout());
        marco.setBackground(Estilo.FONDO);
        JPanel superior = new JPanel(new BorderLayout());
        superior.setBackground(Estilo.FONDO);
        if (!titulo.isEmpty()) {
            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
            lblTitulo.setFont(Estilo.fuenteTitulo(Estilo.TITULO_PANTALLA));
            lblTitulo.setForeground(Estilo.TEXTO);
            lblTitulo.setBorder(new EmptyBorder(14, 10, 6, 10));
            superior.add(lblTitulo, BorderLayout.NORTH);
        }
        marco.add(superior, BorderLayout.NORTH);
        if (margen > 0) {
            JPanel centrado = new JPanel();
            centrado.setLayout(new GridBagLayout());
            centrado.setBackground(Estilo.FONDO);
            GridBagConstraints restricciones = new GridBagConstraints();
            restricciones.fill = GridBagConstraints.HORIZONTAL;
            restricciones.weightx = 1;
            restricciones.insets = new Insets(0, margen, 0, margen);
            centrado.add(panel, restricciones);
            marco.add(centrado, BorderLayout.CENTER);
        } else {
            marco.add(panel, BorderLayout.CENTER);
        }
        return marco;
    }
}