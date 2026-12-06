package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import logica.CursoPosgrado;
import logica.Docente;

// Elementos comunes que dan el mismo aspecto a todos los formularios
public final class Formularios {

    private Formularios() {
    }

    // Mensaje en color naranja para indicar qu\u00E9 falta antes de poder registrar
    public static JLabel aviso() {
        JLabel etiqueta = new JLabel(" ");
        etiqueta.setForeground(new Color(150, 60, 0));
        return etiqueta;
    }

    // Coloca el formulario arriba, con su altura natural, sin estirar los campos
    public static JPanel envolver(JPanel formulario) {
        JPanel envoltorio = new JPanel();
        envoltorio.setLayout(new BorderLayout());
        envoltorio.add(formulario, BorderLayout.NORTH);
        return envoltorio;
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