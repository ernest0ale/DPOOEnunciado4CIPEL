package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import logica.CursoPosgrado;
import logica.Docente;

// Elementos comunes que dan el mismo aspecto a todos los formularios
public final class Formularios {

    private Formularios() {
    }

    // Mensaje en color naranja para indicar qué falta antes de poder registrar
    public static JLabel aviso() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setForeground(new Color(150, 60, 0));
        return etiqueta;
    }

    // Etiqueta de estado para tablas y listados (mismo rol que aviso() en formularios)
    public static JLabel estado() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setBorder(new EmptyBorder(0, 10, 0, 10));
        return etiqueta;
    }

    // Coloca el formulario arriba, con su altura natural, sin estirar los campos
    public static JPanel envolver(JPanel formulario) {
        JPanel envoltorio = new JPanel();
        envoltorio.setLayout(new BorderLayout());
        envoltorio.add(formulario, BorderLayout.NORTH);
        return envoltorio;
    }

    // Barra de acciones estándar: los botones se reparten en partes iguales.
    public static JPanel barraAcciones(JButton... botones) {
        JPanel barra = new JPanel();
        barra.setLayout(new GridLayout(1, botones.length, 10, 10));
        for (int i = 0; i < botones.length; i++) {
            barra.add(botones[i]);
        }
        return barra;
    }

    public static JComboBox<Docente> comboDocentes() {
        JComboBox<Docente> combo = new JComboBox<Docente>();
        combo.setRenderer(new RenderizadorDocente());
        return combo;
    }

    public static JComboBox<CursoPosgrado> comboCursos() {
        JComboBox<CursoPosgrado> combo = new JComboBox<CursoPosgrado>();
        combo.setRenderer(new RenderizadorCurso());
        return combo;
    }

    // Muestra a un docente como "Nombre (CI)"
    public static class RenderizadorDocente extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            if (valor instanceof Docente) {
                Docente d = (Docente) valor;
                setText(d.getNombre() + " (" + d.getCi() + ")");
            }
            return this;
        }
    }

    // Muestra un curso solo con su tema
    public static class RenderizadorCurso extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean seleccionado, boolean conFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
            if (valor instanceof CursoPosgrado) {
                setText(((CursoPosgrado) valor).getTema());
            }
            return this;
        }
    }
}