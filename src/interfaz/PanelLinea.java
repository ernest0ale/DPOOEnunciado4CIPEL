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
	Todo lo relacionado con las líneas de investigación, en dos pestañas que siguen
	el orden de trabajo: crear la línea con su responsable y añadir los participantes.
 */
public class PanelLinea extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final JTabbedPane pestanas;

    public PanelLinea(final Navegador navegador) {
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        pestanas = new JTabbedPane(JTabbedPane.TOP);
        pestanas.addTab("Crear l\u00EDnea", new PestanaCrearLinea());
        pestanas.addTab("Participantes", new PestanaParticipantes());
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

    // Recarga los datos de la pesta\u00F1a visible, para que incluya lo registrado en las otras
    private void actualizarPestanaActual() {
        Component actual = pestanas.getSelectedComponent();
        if (actual instanceof Actualizable) {
            ((Actualizable) actual).actualizar();
        }
    }

    @Override
    public String getTitulo() {
        return "L\u00EDneas de investigaci\u00F3n: crear y a\u00F1adir participantes";
    }

    @Override
    public void alMostrar() {
        actualizarPestanaActual();
    }
}