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

    public PanelAyuda(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(0, 8));

        JScrollPane scrollPane = new JScrollPane();
        add(scrollPane, BorderLayout.CENTER);

        JTextArea txtAyuda = new JTextArea();
        txtAyuda.setEditable(false);
        txtAyuda.setLineWrap(true);
        txtAyuda.setWrapStyleWord(true);
        txtAyuda.setBackground(Estilo.FONDO_PANEL);
        txtAyuda.setForeground(Estilo.TEXTO);
        txtAyuda.setFont(Estilo.fuenteFormulario());
        txtAyuda.setText("CIPEL - Control de Actividad Investigativa\n\n"
                + "Para qu\u00E9 sirve:\n"
                + "Este programa lleva el control de la actividad investigativa y de posgrado "
                + "de la facultad. Permite registrar departamentos, docentes, estudiantes, "
                + "l\u00EDneas de investigaci\u00F3n, resultados (art\u00EDculos, cap\u00EDtulos y ponencias) "
                + "y cursos de posgrado, y consultar reportes por a\u00F1o.\n\n"
                + "C\u00F3mo empezar:\n"
                + "En la pantalla de inicio tiene dos grupos de acciones:\n"
                + "- Registrar: abrir el asistente de registro manual o cargar los datos de prueba.\n"
                + "- Consultar: ver los datos o los reportes.\n\n"
                + "Orden recomendado para registrar datos manualmente:\n"
                + "1. Facultad, departamentos y plan de estudios: cree primero la facultad; sin ella "
                + "no se pueden crear departamentos ni plan.\n"
                + "2. Docentes y estudiantes: cada docente pertenece a un departamento.\n"
                + "3. L\u00EDneas de investigaci\u00F3n: cree la l\u00EDnea con su docente responsable y a\u00F1ada "
                + "participantes con su tema.\n"
                + "4. Art\u00EDculos, cap\u00EDtulos y ponencias: registre los resultados de cada investigador.\n"
                + "5. Cursos de posgrado y maestr\u00EDa: cree cursos, matricule docentes y asigne notas. "
                + "Desde la p\u00E1gina Matr\u00EDcula puede inscribir al docente en la maestr\u00EDa.\n\n"
                + "Cosas a tener en cuenta:\n"
                + "- Solo puede haber una facultad y un plan de estudios.\n"
                + "- Un docente debe estar en un departamento antes de ser responsable de una l\u00EDnea.\n"
                + "- Solo los docentes con categor\u00EDa cient\u00EDfica Doctor pueden impartir cursos.\n"
                + "- La nota de un curso es un entero entre 2 y 5; se aprueba con 3 o m\u00E1s.\n"
                + "- Los nombres no pueden estar vac\u00EDos ni contener n\u00FAmeros.\n"
                + "- El CI debe tener 11 d\u00EDgitos.\n\n"
                + "Consultas y reportes:\n"
                + "Use Ver datos para consultar, modificar o eliminar registros. "
                + "Use Ver reportes para generar los cuatro reportes por a\u00F1o.\n\n"
                + "El men\u00FA Archivo \u2192 Exportar datos... guarda una copia del archivo de datos. "
                + "El men\u00FA Archivo \u2192 Salir cierra el programa desde cualquier pantalla. "
                + "El men\u00FA Ayuda \u2192 Ayuda y Cr\u00E9ditos abre esta pantalla.\n\n"
                + "En L\u00EDneas y Cursos se navega con Anterior y Siguiente (< >); cada p\u00E1gina tiene "
                + "su propio bot\u00F3n principal.\n\n"
                + "Los datos se guardan solos en la carpeta datos (archivo cipel.txt) "
                + "despu\u00E9s de cada cambio y se cargan al abrir el programa.\n\n"
                + "Autores:\n"
                + "- Armando Villavicencio Meneses\n"
                + "- Ernesto Alejandro Garc\u00EDa Seuret\n\n"
                + "Asignatura: Dise\u00F1o y Programaci\u00F3n Orientada a Objetos\n"
                + "Carrera: Ingenier\u00EDa Inform\u00E1tica\n"
                + "CUJAE, 2026");
        txtAyuda.setCaretPosition(0);
        scrollPane.setViewportView(txtAyuda);

        JPanel panelBoton = new JPanel();
        panelBoton.setBackground(Estilo.FONDO);
        panelBoton.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        add(panelBoton, BorderLayout.SOUTH);

        JButton btnCerrar = Formularios.botonSecundario("Volver");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.inicio);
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