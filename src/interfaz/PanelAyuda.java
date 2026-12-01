package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class PanelAyuda extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;

    private final Navegador navegador;

    public PanelAyuda(final Navegador navegador) {
        this.navegador = navegador;
        contentPane = this;
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(new BorderLayout(0, 8));

        JScrollPane scrollPane = new JScrollPane();
        contentPane.add(scrollPane, BorderLayout.CENTER);

        JTextArea txtAyuda = new JTextArea();
        txtAyuda.setEditable(false);
        txtAyuda.setLineWrap(true);
        txtAyuda.setWrapStyleWord(true);
        txtAyuda.setText("CIPEL - Control de Actividad Investigativa\n\n"
                + "Finalidad:\n"
                + "Sistema de gestión de la actividad investigativa y de posgrado de la facultad, "
                + "que permite registrar investigadores, resultados, líneas, cursos y matrículas, "
                + "y consultar reportes por año.\n\n"
                + "Cómo usarlo:\n"
                + "1. Inicie los datos automáticamente (datos de prueba) o manualmente. Todo el programa se maneja en una sola ventana: use el botón Volver para regresar a la pantalla anterior.\n"
                + "2. En Iniciar datos manualmente registre, en este orden: en Estructura, la facultad, "
                + "sus departamentos y el plan de estudios; los investigadores (cada docente pertenece a "
                + "un departamento); en Estructura, las líneas, las participaciones y las matrículas en la "
                + "maestría; los cursos de posgrado y sus matrículas; y los resultados investigativos.\n"
                + "3. Las notas se asignan desde la pantalla Curso de posgrado, pestaña Asignar nota.\n"
                + "4. Los nombres (facultad, departamento, plan, línea, investigador, curso y autor) no pueden estar vacíos ni contener números.\n"
                + "5. Con Ver datos consulte, modifique o elimine los registros, y con Ver reportes "
                + "consulte los reportes indicando el año.\n\n"
                + "Autores:\n"
                + "- Armando Villavicencio Meneses\n"
                + "- Ernesto Alejandro García Seuret\n\n"
                + "Asignatura: Diseño y Programación Orientada a Objetos\n"
                + "Carrera: Ingeniería Informática\n"
                + "CUJAE, 2026");
        txtAyuda.setCaretPosition(0);
        scrollPane.setViewportView(txtAyuda);

        JPanel panelBoton = new JPanel();
        panelBoton.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        contentPane.add(panelBoton, BorderLayout.SOUTH);

        JButton btnCerrar = new JButton("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.INICIO);
            }
        });
        panelBoton.add(btnCerrar);
    }
    @Override
    public String getTitulo() {
        return "Ayuda y Créditos";
    }

    @Override
    public void alMostrar() {
    }
}
