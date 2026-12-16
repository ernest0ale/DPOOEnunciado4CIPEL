package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import logica.CursoPosgrado;
import logica.Docente;

// Elementos comunes que dan el mismo aspecto a todos los formularios
public final class Formularios {

    private Formularios() {
    }

    public static JLabel aviso() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setForeground(Estilo.AVISO);
        etiqueta.setFont(Estilo.fuenteFormulario());
        etiqueta.setBorder(new EmptyBorder(4, 8, 4, 8));
        return etiqueta;
    }

    public static JLabel estado() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setForeground(Estilo.TEXTO_SECUNDARIO);
        etiqueta.setFont(Estilo.fuenteFormulario());
        etiqueta.setBorder(new EmptyBorder(0, 10, 0, 10));
        return etiqueta;
    }

    public static JPanel envolver(JPanel formulario) {
        JPanel envoltorio = new JPanel();
        envoltorio.setLayout(new BorderLayout());
        envoltorio.setBackground(Estilo.FONDO);
        envoltorio.add(formulario, BorderLayout.NORTH);
        return envoltorio;
    }

    public static void aplicarHover(final JButton boton, final Color normal, final Color hover) {
        boton.setBackground(normal);
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(normal);
                }
            }
        });
    }

    public static JButton botonPrimario(String texto) {
        final JButton boton = new JButton(texto);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setFont(Estilo.fuenteFormulario().deriveFont(Font.BOLD));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.PRIMARIO_OSCURO),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        aplicarHover(boton, Estilo.PRIMARIO, Estilo.PRIMARIO_HOVER);
        return boton;
    }

    public static JButton botonSecundario(String texto) {
        final JButton boton = new JButton(texto);
        boton.setForeground(Estilo.TEXTO);
        boton.setFocusPainted(false);
        boton.setFont(Estilo.fuenteFormulario());
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        aplicarHover(boton, Estilo.SECUNDARIO, Estilo.SECUNDARIO_HOVER);
        return boton;
    }

    public static JButton botonPeligro(String texto) {
        final JButton boton = new JButton(texto);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setFont(Estilo.fuenteFormulario().deriveFont(Font.BOLD));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.PELIGRO_OSCURO),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        aplicarHover(boton, Estilo.PELIGRO, Estilo.PELIGRO_HOVER);
        return boton;
    }

    public static JPanel panel(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Estilo.FONDO_TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                new EmptyBorder(12, 12, 12, 12)));
        if (titulo != null && !titulo.isEmpty()) {
            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
            etiqueta.setForeground(Estilo.TEXTO);
            panel.add(etiqueta, BorderLayout.NORTH);
        }
        return panel;
    }

    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Estilo.TEXTO);
        etiqueta.setFont(Estilo.fuenteFormulario());
        return etiqueta;
    }

    public static JTextField campo(String tooltip) {
        JTextField campo = new JTextField();
        campo.setToolTipText(tooltip);
        campo.setBackground(Estilo.FONDO_TARJETA);
        campo.setForeground(Estilo.TEXTO);
        campo.setCaretColor(Estilo.PRIMARIO);
        campo.setFont(Estilo.fuenteFormulario());
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                new EmptyBorder(4, 6, 4, 6)));
        return campo;
    }

    public static <T> JComboBox<T> combo(String tooltip) {
        JComboBox<T> combo = new JComboBox<T>();
        combo.setToolTipText(tooltip);
        combo.setBackground(Estilo.FONDO_TARJETA);
        combo.setForeground(Estilo.TEXTO);
        combo.setFont(Estilo.fuenteFormulario());
        Estilo.aplicarFlechaBlanca(combo);
        return combo;
    }

    public static JComboBox<Docente> comboDocentes() {
        JComboBox<Docente> combo = new JComboBox<Docente>();
        combo.setBackground(Estilo.FONDO_TARJETA);
        combo.setForeground(Estilo.TEXTO);
        combo.setFont(Estilo.fuenteFormulario());
        Estilo.aplicarFlechaBlanca(combo);
        combo.setRenderer(new RenderizadorDocente());
        return combo;
    }

    public static JComboBox<CursoPosgrado> comboCursos() {
        JComboBox<CursoPosgrado> combo = new JComboBox<CursoPosgrado>();
        combo.setBackground(Estilo.FONDO_TARJETA);
        combo.setForeground(Estilo.TEXTO);
        combo.setFont(Estilo.fuenteFormulario());
        Estilo.aplicarFlechaBlanca(combo);
        combo.setRenderer(new RenderizadorCurso());
        return combo;
    }

    public static class RenderizadorDocente extends Estilo.ComboOscuro {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            setFont(Estilo.fuenteFormulario());
            if (valor instanceof Docente) {
                Docente d = (Docente) valor;
                setText(d.getNombre() + " (" + d.getCi() + ")");
            }
            return this;
        }
    }

    public static class RenderizadorCurso extends Estilo.ComboOscuro {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            setFont(Estilo.fuenteFormulario());
            if (valor instanceof CursoPosgrado) {
                setText(((CursoPosgrado) valor).getTema());
            }
            return this;
        }
    }

    // Reemplaza el SOUTH de la página por una barra [principal] [Volver al inicio]
    public static void agregarVolverAlInicioAlLadoDelPrincipal(JPanel panelPagina,
                                                               final Navegador navegador) {
        if (panelPagina.getLayout() instanceof BorderLayout) {
            BorderLayout bl = (BorderLayout) panelPagina.getLayout();
            Component sur = bl.getLayoutComponent(BorderLayout.SOUTH);
            if (sur instanceof JPanel) {
                JPanel panelSur = (JPanel) sur;
                JButton principal = buscarBotonPrincipal(panelSur);
                if (principal != null) {
                    Container padrePrincipal = principal.getParent();
                    if (padrePrincipal != null) {
                        padrePrincipal.remove(principal);
                    }
                    panelPagina.remove(sur);
                    JPanel barra = new JPanel(new GridLayout(1, 2, 10, 0));
                    barra.setBackground(Estilo.FONDO);
                    JButton volver = Formularios.botonSecundario("Volver al inicio");
                    volver.addActionListener(new java.awt.event.ActionListener() {
                        @Override
                        public void actionPerformed(java.awt.event.ActionEvent e) {
                            navegador.mostrar(Navegador.inicio);
                        }
                    });
                    barra.add(principal);
                    barra.add(volver);
                    panelPagina.add(barra, BorderLayout.SOUTH);
                }
            }
        }
    }

    private static JButton buscarBotonPrincipal(Container contenedor) {
        JButton encontrado = null;
        Component[] hijos = contenedor.getComponents();
        for (int i = 0; i < hijos.length && encontrado == null; i++) {
            if (hijos[i] instanceof JButton) {
                JButton b = (JButton) hijos[i];
                if (Estilo.PRIMARIO.equals(b.getBackground())) {
                    encontrado = b;
                }
            } else if (hijos[i] instanceof Container) {
                encontrado = buscarBotonPrincipal((Container) hijos[i]);
            }
        }
        return encontrado;
    }
}