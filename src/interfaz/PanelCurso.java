package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/*
	Todo lo relacionado con los cursos de posgrado, en tres pestañas que siguen el orden
	de trabajo: crear el curso, matricular docentes y asignar las notas.
 */
public class PanelCurso extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final JTabbedPane pestanas;

    public PanelCurso(final Navegador navegador) {
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        pestanas = new JTabbedPane(JTabbedPane.TOP);
        pestanas.addTab("Crear curso", new PestanaCrearCurso());
        pestanas.addTab("Matr\u00EDcula", new PestanaMatricula());
        pestanas.addTab("Asignar notas", new PestanaNotas());
        pestanas.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                actualizarPestanaActual();
            }
        });
        add(pestanas, BorderLayout.CENTER);

        JPanel panelVolver = new JPanel();
        panelVolver.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
        add(panelVolver, BorderLayout.SOUTH);

        JButton btnVolver = new JButton("Volver");
        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.DATOS_MANUALES);
            }
        });
        panelVolver.add(btnVolver);
    }

    // Recarga los datos de la pesta\u00F1a visible, para que incluya lo registrado en las otras.
    private void actualizarPestanaActual() {
        Component actual = pestanas.getSelectedComponent();
        if (actual instanceof Actualizable) {
            ((Actualizable) actual).actualizar();
        }
    }

    @Override
    public String getTitulo() {
        return "Cursos de posgrado: crear, matricular y asignar notas";
    }

    @Override
    public void alMostrar() {
        actualizarPestanaActual();
    }
}
