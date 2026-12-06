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

    private final Navegador navegador;

    public PanelAyuda(final Navegador navegador) {
        this.navegador = navegador;
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(0, 8));

        JScrollPane scrollPane = new JScrollPane();
        add(scrollPane, BorderLayout.CENTER);

        JTextArea txtAyuda = new JTextArea();
        txtAyuda.setEditable(false);
        txtAyuda.setLineWrap(true);
        txtAyuda.setWrapStyleWord(true);
        txtAyuda.setText("CIPEL - Control de Actividad Investigativa\n\n"
                + "Finalidad:\n"
                + "Sistema de gesti\u00F3n de la actividad investigativa y de posgrado de la facultad, "
                + "que permite registrar investigadores, resultados, l\u00EDneas, cursos y matr\u00EDculas, "
                + "y consultar reportes por a\u00F1o.\n\n"
                + "C\u00F3mo usarlo:\n"
                + "1. Inicie los datos autom\u00E1ticamente (datos de prueba) o manualmente. Todo el programa "
                + "se maneja en una sola ventana: use el bot\u00F3n Volver para regresar a la pantalla anterior.\n"
                + "2. En Iniciar datos manualmente siga este orden, que coincide con el de las dependencias:\n"
                + "   1) Estructura: facultad, departamentos y plan de estudios de la maestr\u00EDa.\n"
                + "   2) Investigadores: docentes (cada uno en un departamento) y estudiantes.\n"
                + "   3) L\u00EDneas de investigaci\u00F3n: cree la l\u00EDnea con su docente responsable y, en la "
                + "pesta\u00F1a Participantes, a\u00F1ada investigadores con su tema.\n"
                + "   4) Resultados investigativos: art\u00EDculos, cap\u00EDtulos y ponencias.\n"
                + "   5) Cursos de posgrado: crear curso, matricular docentes en \u00E9l y asignar notas.\n"
                + "   6) Matr\u00EDcula en la maestr\u00EDa: inscribir al docente en el programa.\n"
                + "3. Requisitos a tener en cuenta:\n"
                + "   - Solo puede haber una facultad y un plan de estudios.\n"
                + "   - Un docente debe pertenecer a un departamento antes de poder ser responsable de "
                + "una l\u00EDnea o matricularse en la maestr\u00EDa.\n"
                + "   - Solo los docentes con categor\u00EDa cient\u00EDfica Doctor pueden impartir cursos de posgrado.\n"
                + "   - La nota de un curso la emite su profesor y debe estar entre 2 y 5.\n"
                + "   - Matr\u00EDcula en la maestr\u00EDa (programa) y matr\u00EDcula en un curso (asignatura) son "
                + "distintas: el visto bueno se obtiene al sumar los cr\u00E9ditos de los cursos aprobados.\n"
                + "4. Los nombres (facultad, departamento, plan, l\u00EDnea, investigador, curso y autor) no pueden "
                + "estar vac\u00EDos ni contener n\u00FAmeros.\n"
                + "5. Con Ver datos consulte, modifique o elimine los registros; con Ver reportes consulte "
                + "los reportes eligiendo el a\u00F1o.\n"
                + "6. Los datos se guardan solos en la carpeta datos (archivo cipel.txt) despu\u00E9s de cada "
                + "cambio y se cargan al abrir el programa.\n\n"
                + "Autores:\n"
                + "- Armando Villavicencio Meneses\n"
                + "- Ernesto Alejandro Garc\u00EDa Seuret\n\n"
                + "Asignatura: Dise\u00F1o y Programaci\u00F3n Orientada a Objetos\n"
                + "Carrera: Ingenier\u00EDa Inform\u00E1tica\n"
                + "CUJAE, 2026");
        txtAyuda.setCaretPosition(0);
        scrollPane.setViewportView(txtAyuda);

        JPanel panelBoton = new JPanel();
        panelBoton.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        add(panelBoton, BorderLayout.SOUTH);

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
        return "Ayuda y Cr\u00E9ditos";
    }

    @Override
    public void alMostrar() {
    }
}