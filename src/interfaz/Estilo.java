package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Enumeration;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;

// Ajustes visuales comunes a toda la aplicación.
public final class Estilo {

    private static final float TAMANO_FUENTE = 14f;

    public static final float TITULO_GRANDE = 22f;
    public static final float TITULO_PANTALLA = 18f;
    public static final float TITULO_SECCION = 14f;
    public static final float TITULO_MENU = 14f;

    // Paleta oscura
    public static final Color FONDO = new Color(0x1A, 0x22, 0x2E);
    public static final Color FONDO_PANEL = new Color(0x25, 0x30, 0x3E);
    public static final Color FONDO_TARJETA = new Color(0x2D, 0x3A, 0x4A);
    public static final Color BORDE = new Color(0x47, 0x55, 0x69);
    public static final Color BORDE_SUAVE = new Color(0x3B, 0x4A, 0x5C);
    public static final Color TEXTO = new Color(0xF1, 0xF5, 0xF9);
    public static final Color TEXTO_SECUNDARIO = new Color(0xCB, 0xD5, 0xE1);
    public static final Color MENU = new Color(0x11, 0x18, 0x27);
    public static final Color MENU_TEXTO = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TOOLBAR = new Color(0x1E, 0x29, 0x3B);
    public static final Color TOOLBAR_TEXTO = new Color(0xF1, 0xF5, 0xF9);
    public static final Color PRIMARIO = new Color(0x06, 0xB6, 0xD4);
    public static final Color PRIMARIO_OSCURO = new Color(0x08, 0x91, 0xB2);
    public static final Color SECUNDARIO = new Color(0x33, 0x41, 0x55);
    public static final Color SECUNDARIO_OSCURO = new Color(0x47, 0x55, 0x69);
    public static final Color PELIGRO = new Color(0xEF, 0x44, 0x44);
    public static final Color PELIGRO_OSCURO = new Color(0xDC, 0x26, 0x26);
    public static final Color AVISO = new Color(0xF5, 0x9E, 0x0B);
    public static final Color AVISO_FONDO = new Color(0x45, 0x1A, 0x03);
    public static final Color EXITO = new Color(0x10, 0xB9, 0x81);

    public static final Color PRIMARIO_HOVER = new Color(0x22, 0xD3, 0xEE);
    public static final Color SECUNDARIO_HOVER = new Color(0x47, 0x55, 0x69);
    public static final Color PELIGRO_HOVER = new Color(0xF8, 0x71, 0x71);

    // Tablas
    public static final Color TABLA_FONDO = new Color(0x1E, 0x26, 0x32);
    public static final Color TABLA_FILA_ALTERNA = new Color(0x25, 0x30, 0x3E);
    public static final Color TABLA_SELECCION = new Color(0x08, 0x91, 0xB2);
    public static final Color TABLA_CABECERA = new Color(0x33, 0x41, 0x55);
    public static final Color TABLA_GRILLA = new Color(0x3B, 0x4A, 0x5C);

    private Estilo() {
    }

    public static void ajustarFuentes() {
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            if (clave.toString().endsWith(".font")) {
                Font fuente = UIManager.getFont(clave);
                if (fuente != null) {
                    UIManager.put(clave, new FontUIResource(fuente.deriveFont(fuente.getStyle(), TAMANO_FUENTE)));
                }
            }
        }
    }

    public static void aplicarPaleta() {
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Panel.foreground", TEXTO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.disabledForeground", TEXTO_SECUNDARIO);
        UIManager.put("Button.background", SECUNDARIO);
        UIManager.put("Button.foreground", TEXTO);
        UIManager.put("TextField.background", FONDO_TARJETA);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", PRIMARIO);
        UIManager.put("TextArea.background", FONDO_TARJETA);
        UIManager.put("TextArea.foreground", TEXTO);
        UIManager.put("ComboBox.background", FONDO_TARJETA);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", PRIMARIO);
        UIManager.put("ComboBox.selectionForeground", MENU);
        UIManager.put("List.background", FONDO_TARJETA);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("List.selectionBackground", PRIMARIO);
        UIManager.put("List.selectionForeground", MENU);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("Viewport.background", FONDO_TARJETA);
        UIManager.put("MenuBar.background", MENU);
        UIManager.put("MenuBar.foreground", MENU_TEXTO);
        UIManager.put("Menu.background", MENU);
        UIManager.put("Menu.foreground", MENU_TEXTO);
        UIManager.put("MenuItem.background", FONDO_PANEL);
        UIManager.put("MenuItem.foreground", TEXTO);
        UIManager.put("ToolTip.background", MENU);
        UIManager.put("ToolTip.foreground", MENU_TEXTO);
        UIManager.put("OptionPane.background", FONDO_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
    }

    public static void aplicarEstiloTabla(JTable tabla) {
        tabla.setBackground(TABLA_FONDO);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(TABLA_GRILLA);
        tabla.setSelectionBackground(TABLA_SELECCION);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setShowGrid(true);
        DefaultTableCellRenderer render = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                if (!sel) {
                    c.setBackground(fila % 2 == 0 ? TABLA_FONDO : TABLA_FILA_ALTERNA);
                    c.setForeground(TEXTO);
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, render);
        javax.swing.table.JTableHeader header = tabla.getTableHeader();
        header.setBackground(TABLA_CABECERA);
        header.setForeground(TEXTO);
        header.setFont(tabla.getFont().deriveFont(Font.BOLD));
        header.setBorder(BorderFactory.createLineBorder(TABLA_GRILLA));
    }

    public static void aplicarFlechaBlanca(final JComboBox<?> combo) {
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton boton = new JButton("\u25BC");
                boton.setForeground(Color.WHITE);
                boton.setBackground(PRIMARIO_OSCURO);
                boton.setFocusPainted(false);
                boton.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
                boton.setOpaque(true);
                return boton;
            }

            @Override
            public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds,
                    boolean hasFocus) {
                g.setColor(FONDO_TARJETA);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARIO_OSCURO),
                BorderFactory.createEmptyBorder(2, 6, 2, 2)));
        combo.setBackground(FONDO_TARJETA);
        combo.setForeground(TEXTO);
        if (combo.getRenderer() == null
                || combo.getRenderer() instanceof javax.swing.plaf.UIResource) {
            combo.setRenderer(new ComboOscuro());
        }
    }

    public static class ComboOscuro extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            if (seleccionado) {
                setBackground(PRIMARIO_OSCURO);
                setForeground(Color.WHITE);
            } else {
                setBackground(FONDO_TARJETA);
                setForeground(TEXTO);
            }
            setOpaque(true);
            return this;
        }
    }

    // =========================================================================
    // PAGINADOR OSCURO CON ANTERIOR / SIGUIENTE (< >)
    // =========================================================================
    public static PaginadorOscuro crearPaginador(String[] titulos, JPanel[] paginas) {
        return new PaginadorOscuro(titulos, paginas);
    }

    public static class PaginadorOscuro extends JPanel {
        private static final long serialVersionUID = 1L;

        private final CardLayout card;
        private final JPanel contenido;
        private final JLabel lblTituloPagina;
        private final JButton btnAnterior;
        private final JButton btnSiguiente;
        private final JLabel lblIndicador;
        private final String[] titulos;
        private final JPanel[] paginas;
        private int paginaActual = 0;

        public PaginadorOscuro(final String[] titulos, JPanel[] paginas) {
            this.titulos = titulos;
            this.paginas = paginas;

            setLayout(new BorderLayout(0, 6));
            setBackground(FONDO);
            setOpaque(true);

            JPanel cabecera = new JPanel(new BorderLayout(8, 0));
            cabecera.setBackground(FONDO);
            cabecera.setBorder(new EmptyBorder(4, 0, 4, 0));
            lblTituloPagina = new JLabel(" ");
            lblTituloPagina.setFont(fuenteTitulo(TITULO_SECCION));
            lblTituloPagina.setForeground(TEXTO);
            cabecera.add(lblTituloPagina, BorderLayout.WEST);

            lblIndicador = new JLabel(" ");
            lblIndicador.setForeground(TEXTO_SECUNDARIO);
            lblIndicador.setHorizontalAlignment(SwingConstants.RIGHT);
            cabecera.add(lblIndicador, BorderLayout.EAST);
            add(cabecera, BorderLayout.NORTH);

            card = new CardLayout();
            contenido = new JPanel(card);
            contenido.setBackground(FONDO);
            contenido.setOpaque(true);
            for (int i = 0; i < paginas.length; i++) {
                paginas[i].setBackground(FONDO);
                JPanel envoltorio = new JPanel(new BorderLayout());
                envoltorio.setBackground(FONDO);
                envoltorio.add(paginas[i], BorderLayout.NORTH);
                contenido.add(envoltorio, String.valueOf(i));
            }
            add(contenido, BorderLayout.CENTER);

            JPanel pie = new JPanel(new BorderLayout(8, 0));
            pie.setBackground(FONDO);
            pie.setBorder(new EmptyBorder(6, 0, 0, 0));

            btnAnterior = Formularios.botonSecundario("\u2039  Anterior");
            btnAnterior.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (paginaActual > 0) {
                        mostrar(paginaActual - 1);
                    }
                }
            });
            btnSiguiente = Formularios.botonPrimario("Siguiente  \u203A");
            btnSiguiente.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (paginaActual < titulos.length - 1) {
                        mostrar(paginaActual + 1);
                    }
                }
            });

            JPanel panelIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            panelIzq.setBackground(FONDO);
            panelIzq.add(btnAnterior);
            JPanel panelDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            panelDer.setBackground(FONDO);
            panelDer.add(btnSiguiente);
            pie.add(panelIzq, BorderLayout.WEST);
            pie.add(panelDer, BorderLayout.EAST);
            add(pie, BorderLayout.SOUTH);

            if (titulos.length > 0) {
                mostrar(0);
            }
        }

        public void mostrar(int idx) {
            paginaActual = idx;
            card.show(contenido, String.valueOf(idx));
            lblTituloPagina.setText(titulos[idx]);
            lblIndicador.setText("P\u00E1gina " + (idx + 1) + " de " + titulos.length);
            btnAnterior.setEnabled(idx > 0);
            btnSiguiente.setEnabled(idx < titulos.length - 1);
            if (idx == titulos.length - 1) {
                btnSiguiente.setText("Fin");
            } else {
                btnSiguiente.setText("Siguiente  \u203A");
            }
            Component actual = paginas[idx];
            if (actual instanceof Actualizable) {
                ((Actualizable) actual).actualizar();
            }
        }

        public int getPaginaActual() {
            return paginaActual;
        }

        public void actualizarPaginaActual() {
            Component actual = paginas[paginaActual];
            if (actual instanceof Actualizable) {
                ((Actualizable) actual).actualizar();
            }
        }
    }

    // =========================================================================
    // DIÁLOGOS OSCUROS
    // =========================================================================
    public static int mostrarConfirmacion(Component padre, String mensaje, String titulo) {
        final JDialog dialog = crearDialogo(padre, titulo);
        final int[] resultado = {JOptionPane.CANCEL_OPTION};
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBackground(FONDO_PANEL);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        JLabel lbl = new JLabel("<html><body style='width:320px'>" + mensaje + "</body></html>");
        lbl.setForeground(TEXTO);
        contenido.add(lbl, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setBackground(FONDO_PANEL);
        final JButton si = Formularios.botonPrimario("S\u00ED");
        final JButton no = Formularios.botonSecundario("No");
        si.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resultado[0] = JOptionPane.YES_OPTION;
                dialog.dispose();
            }
        });
        no.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resultado[0] = JOptionPane.NO_OPTION;
                dialog.dispose();
            }
        });
        botones.add(si);
        botones.add(no);
        contenido.add(botones, BorderLayout.SOUTH);
        dialog.setContentPane(contenido);
        dialog.pack();
        dialog.setLocationRelativeTo(padre);
        dialog.setVisible(true);
        return resultado[0];
    }

    public static void mostrarMensaje(Component padre, String mensaje, String titulo, boolean error) {
        final JDialog dialog = crearDialogo(padre, titulo);
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBackground(FONDO_PANEL);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        JLabel lbl = new JLabel("<html><body style='width:320px'>" + mensaje + "</body></html>");
        lbl.setForeground(error ? PELIGRO : TEXTO);
        contenido.add(lbl, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setBackground(FONDO_PANEL);
        final JButton aceptar = Formularios.botonPrimario("Aceptar");
        aceptar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        botones.add(aceptar);
        contenido.add(botones, BorderLayout.SOUTH);
        dialog.setContentPane(contenido);
        dialog.pack();
        dialog.setLocationRelativeTo(padre);
        dialog.setVisible(true);
    }

    private static JDialog crearDialogo(Component padre, String titulo) {
        Window ventana = (padre instanceof Window)
                ? (Window) padre
                : SwingUtilities.getWindowAncestor(padre);
        JDialog dialog;
        if (ventana instanceof Frame) {
            dialog = new JDialog((Frame) ventana, titulo);
        } else if (ventana instanceof Dialog) {
            dialog = new JDialog((Dialog) ventana, titulo);
        } else {
            dialog = new JDialog();
            dialog.setTitle(titulo);
        }
        dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        return dialog;
    }

    public static void oscurecer(JComponent comp) {
        if (comp == null) {
            return;
        }
        comp.setBackground(FONDO_PANEL);
        comp.setForeground(TEXTO);
        if (comp instanceof JFileChooser) {
            JFileChooser fc = (JFileChooser) comp;
            fc.setBackground(FONDO_PANEL);
            fc.setForeground(TEXTO);
            fc.setBorder(BorderFactory.createLineBorder(BORDE));
        } else if (comp instanceof JScrollPane) {
            ((JScrollPane) comp).setBorder(BorderFactory.createLineBorder(BORDE));
            ((JScrollPane) comp).getViewport().setBackground(FONDO_TARJETA);
        } else if (comp instanceof JButton) {
            ((JButton) comp).setBackground(SECUNDARIO);
            ((JButton) comp).setForeground(TEXTO);
            ((JButton) comp).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    new EmptyBorder(4, 10, 4, 10)));
        } else if (comp instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) comp;
            cb.setBackground(FONDO_TARJETA);
            cb.setForeground(TEXTO);
        } else if (comp instanceof JList) {
            ((JList<?>) comp).setBackground(FONDO_TARJETA);
            ((JList<?>) comp).setForeground(TEXTO);
        } else if (comp instanceof JTextField) {
            JTextField tf = (JTextField) comp;
            tf.setBackground(FONDO_TARJETA);
            tf.setForeground(TEXTO);
            tf.setCaretColor(PRIMARIO);
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    new EmptyBorder(4, 6, 4, 6)));
        } else if (comp instanceof JTable) {
            ((JTable) comp).setBackground(FONDO_TARJETA);
            ((JTable) comp).setForeground(TEXTO);
        } else if (comp instanceof JPanel) {
            ((JPanel) comp).setBorder(BorderFactory.createEmptyBorder());
        }
        for (int i = 0; i < comp.getComponentCount(); i++) {
            Component hijo = comp.getComponent(i);
            if (hijo instanceof JComponent) {
                oscurecer((JComponent) hijo);
            }
        }
    }

    public static Font fuenteTitulo(float tamano) {
        return new Font("Segoe UI", Font.BOLD, Math.round(tamano));
    }

    public static Font fuenteMenu() {
        return new Font("Segoe UI", Font.PLAIN, Math.round(TITULO_MENU));
    }

    public static Font fuenteFormulario() {
        return new Font("Segoe UI", Font.PLAIN, Math.round(TAMANO_FUENTE));
    }
}