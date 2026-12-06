package interfaz;

import java.awt.BorderLayout;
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
    private final JPanel panelBotones;

    public PanelDatosManuales(final Navegador navegador) {
        this.navegador = navegador;
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 12));

        panelBotones = new JPanel();
        panelBotones.setLayout(new GridLayout(0, 1, 0, 12));
        add(panelBotones, BorderLayout.CENTER);

        agregarBoton("Estructura", Navegador.ESTRUCTURA);
        agregarBoton("Investigadores", Navegador.INVESTIGADOR);
        agregarBoton("L\u00EDneas de investigaci\u00F3n", Navegador.LINEA);
        agregarBoton("Resultados investigativos", Navegador.RESULTADO);
        agregarBoton("Posgrado y maestr\u00EDa", Navegador.CURSO);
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
        panelBotones.add(boton);
    }

    @Override
    public String getTitulo() {
        return "Iniciar datos manualmente";
    }

    @Override
    public void alMostrar() {
    }
}