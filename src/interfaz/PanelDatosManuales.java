package interfaz;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class PanelDatosManuales extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final Navegador navegador;

    public PanelDatosManuales(final Navegador navegador) {
        this.navegador = navegador;
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new GridLayout(6, 1, 0, 12));

        agregarBoton("Estructura", Navegador.ESTRUCTURA);
        agregarBoton("Investigadores", Navegador.INVESTIGADOR);
        agregarBoton("Curso de posgrado", Navegador.CURSO);
        agregarBoton("Matrícula de posgrado", Navegador.MATRICULA);
        agregarBoton("Resultado investigativo", Navegador.RESULTADO);
        agregarBoton("Volver", Navegador.INICIO);
    }

    private void agregarBoton(String texto, final String pantalla) {
        JButton boton = new JButton(texto);
        boton.setPreferredSize(new Dimension(300, 45));
        boton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(pantalla);
            }
        });
        add(boton);
    }

    @Override
    public String getTitulo() {
        return "Iniciar datos manualmente: ¿qué desea registrar?";
    }

    @Override
    public void alMostrar() {
    }
}
