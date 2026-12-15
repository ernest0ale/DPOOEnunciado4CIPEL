package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import controladores.ServicioEstructura;
import controladores.ServicioInvestigador;
import controladores.ServicioResultado;

/*
    Asistente de registros: muestra una sección a la vez.
    La navegación entre secciones se hace con una fila de botones arriba;
    cada sección conserva sus propias pestañas internas si las tiene
    (Cursos y Líneas). Las secciones bloqueadas quedan deshabilitadas con
    un tooltip que explica qué falta.
 */
public class PanelDatosManuales extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private static final String[] NOMBRES = {
        "Estructura",
        "Investigadores",
        "L\u00EDneas",
        "Resultados",
        "Cursos"
    };

    private static int pasoActual = 0;

    private Navegador navegador;
    private JPanel panelContenido;
    private CardLayout disposicion;
    private JLabel lblSeccion;
    private JLabel lblAviso;
    private JButton[] botonesSeccion;
    private JPanel[] panelesPaso;

    // Reinicia el asistente al primer paso; lo llama PanelInicio al entrar.
    public static void reiniciar() {
        pasoActual = 0;
    }

    public PanelDatosManuales(final Navegador navegador) {
        this.navegador = navegador;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(6, 10, 6, 10));

        add(crearBarraSecciones(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(crearContenido(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        add(crearPie(), BorderLayout.SOUTH);

        irAPaso(pasoActual);
    }

    // Barra superior: botones de sección (sin JTabbedPane para no anidar pestañas)
    private JPanel crearBarraSecciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 4));
        panel.setBorder(new EmptyBorder(2, 2, 6, 2));

        lblSeccion = new JLabel(" ");
        lblSeccion.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
        panel.add(lblSeccion, BorderLayout.NORTH);

        JPanel fila = new JPanel();
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        botonesSeccion = new JButton[NOMBRES.length];
        for (int i = 0; i < NOMBRES.length; i++) {
            final int indice = i;
            JButton boton = new JButton(NOMBRES[i]);
            boton.setFocusPainted(false);
            boton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (indice != pasoActual && pasoHabilitado(indice)) {
                        irAPaso(indice);
                    }
                }
            });
            botonesSeccion[i] = boton;
            fila.add(boton);
            fila.add(Box.createHorizontalStrut(6));
        }
        fila.add(Box.createHorizontalGlue());
        panel.add(fila, BorderLayout.CENTER);
        return panel;
    }

    // Contenido: los 5 paneles reales dentro de un CardLayout
    private JPanel crearContenido() {
        disposicion = new CardLayout();
        panelContenido = new JPanel(disposicion);

        panelesPaso = new JPanel[] {
            new PanelEstructura(navegador),
            new PanelInvestigador(navegador),
            new PanelLinea(navegador),
            new PanelResultado(navegador),
            new PanelCurso(navegador)
        };

        for (int i = 0; i < panelesPaso.length; i++) {
            quitarBotonVolver(panelesPaso[i]);
            panelesPaso[i].setBorder(new EmptyBorder(0, 0, 0, 0));
            panelContenido.add(panelesPaso[i], String.valueOf(i));
        }
        return panelContenido;
    }

    // Quita solo el botón "Volver" de los paneles hijos
    private void quitarBotonVolver(Container contenedor) {
        Component[] hijos = contenedor.getComponents();
        for (int i = 0; i < hijos.length; i++) {
            if (hijos[i] instanceof JButton) {
                JButton boton = (JButton) hijos[i];
                if ("Volver".equals(boton.getText())) {
                    contenedor.remove(boton);
                }
            } else if (hijos[i] instanceof Container) {
                quitarBotonVolver((Container) hijos[i]);
            }
        }
    }

    // Pie: aviso en naranja + Volver al inicio
    private JPanel crearPie() {
        JPanel panel = new JPanel(new BorderLayout(8, 4));
        panel.setBorder(new EmptyBorder(4, 2, 2, 2));

        lblAviso = Formularios.aviso();
        panel.add(lblAviso, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnVolver = new JButton("Volver al inicio");
        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.inicio);
            }
        });
        barra.add(btnVolver);
        panel.add(barra, BorderLayout.SOUTH);
        return panel;
    }

    // Navegación
    private void irAPaso(int indice) {
        pasoActual = indice;
        disposicion.show(panelContenido, String.valueOf(indice));
        actualizarEstado();
        if (panelesPaso[indice] instanceof Pantalla) {
            ((Pantalla) panelesPaso[indice]).alMostrar();
        }
    }

    private void actualizarEstado() {
        lblSeccion.setText(((Pantalla) panelesPaso[pasoActual]).getTitulo());
        for (int i = 0; i < botonesSeccion.length; i++) {
            boolean habilitado = pasoHabilitado(i);
            botonesSeccion[i].setEnabled(habilitado);
            if (habilitado) {
                botonesSeccion[i].setToolTipText(null);
            } else {
                botonesSeccion[i].setToolTipText(mensajeFalta(i));
            }
            // Marcar visualmente la sección actual con un borde hundido
            if (i == pasoActual) {
                botonesSeccion[i].setBorder(BorderFactory.createLoweredBevelBorder());
            } else {
                botonesSeccion[i].setBorder(BorderFactory.createRaisedBevelBorder());
            }
        }
        lblAviso.setText(" ");
    }

    private boolean pasoHabilitado(int indice) {
        boolean habilitado = true;
        if (indice >= 1) {
            habilitado = new ServicioEstructura().hayDatos();
        }
        if (indice >= 2) {
            habilitado = habilitado && new ServicioInvestigador().listarInvestigadores().size() > 0;
        }
        if (indice >= 3) {
            habilitado = habilitado && new ServicioEstructura().listarLineas().size() > 0;
        }
        if (indice >= 4) {
            habilitado = habilitado && new ServicioResultado().listarResultados().size() > 0;
        }
        return habilitado;
    }

    private String mensajeFalta(int indice) {
        String mensaje = "";
        if (indice == 0) {
            mensaje = "Primero debe crear la facultad en Estructura.";
        } else if (indice == 1) {
            mensaje = "Debe existir la facultad antes de registrar investigadores.";
        } else if (indice == 2) {
            mensaje = "Registre al menos un investigador antes de crear l\u00EDneas.";
        } else if (indice == 3) {
            mensaje = "Cree al menos una l\u00EDnea antes de registrar resultados.";
        } else if (indice == 4) {
            mensaje = "Registre al menos un resultado antes de crear cursos.";
        }
        return mensaje;
    }

    @Override
    public String getTitulo() {
        return "Asistente de registros";
    }

    @Override
    public void alMostrar() {
        irAPaso(pasoActual);
    }
}