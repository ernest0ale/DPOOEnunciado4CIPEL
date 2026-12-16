package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import controladores.SistemaCipel;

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

    private final Navegador navegador;
    private final SistemaCipel sistema = SistemaCipel.getInstancia();
    private JPanel panelContenido;
    private CardLayout disposicion;
    private JLabel lblSeccion;
    private JLabel lblAviso;
    private JButton[] botonesSeccion;
    private JPanel[] panelesPaso;

    public static void reiniciar() {
        pasoActual = 0;
    }

    public PanelDatosManuales(final Navegador navegador) {
        this.navegador = navegador;
        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(8, 10, 8, 10));

        add(crearBarraSecciones(), BorderLayout.NORTH);
        add(crearContenido(), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);

        irAPaso(pasoActual);
    }

    private JPanel crearBarraSecciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 4));
        panel.setBackground(Estilo.FONDO);

        lblSeccion = new JLabel(" ");
        lblSeccion.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
        lblSeccion.setForeground(Estilo.TEXTO);
        panel.add(lblSeccion, BorderLayout.NORTH);

        JPanel fila = new JPanel();
        fila.setBackground(Estilo.FONDO);
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));

        botonesSeccion = new JButton[NOMBRES.length];
        for (int i = 0; i < NOMBRES.length; i++) {
            final int indice = i;
            JButton boton = Formularios.botonSecundario(NOMBRES[i]);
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

    private JPanel crearContenido() {
        disposicion = new CardLayout();
        panelContenido = new JPanel(disposicion);
        panelContenido.setBackground(Estilo.FONDO);
        panelesPaso = new JPanel[] {
            new PanelEstructura(navegador),
            new PanelInvestigador(navegador),
            new PanelLinea(navegador),
            new PanelResultado(navegador),
            new PanelCurso(navegador)
        };
        for (int i = 0; i < panelesPaso.length; i++) {
            panelesPaso[i].setBorder(new EmptyBorder(0, 0, 0, 0));
            panelContenido.add(panelesPaso[i], String.valueOf(i));
        }
        return panelContenido;
    }

    private JPanel crearPie() {
        JPanel panel = new JPanel(new BorderLayout(8, 4));
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblAviso = Formularios.aviso();
        panel.add(lblAviso, BorderLayout.NORTH);
        return panel;
    }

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
            botonesSeccion[i].setToolTipText(habilitado ? null : mensajeFalta(i));
            if (i == pasoActual) {
                botonesSeccion[i].setBorder(javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(Estilo.PRIMARIO),
                        new EmptyBorder(6, 12, 6, 12)));
            } else {
                botonesSeccion[i].setBorder(javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(Estilo.BORDE),
                        new EmptyBorder(6, 12, 6, 12)));
            }
        }
        lblAviso.setText(" ");
    }

    private boolean pasoHabilitado(int indice) {
        boolean habilitado = true;
        if (indice >= 1) {
            habilitado = sistema.hayDatos();
        }
        if (indice >= 2) {
            habilitado = habilitado && sistema.listarInvestigadores().size() > 0;
        }
        if (indice >= 3) {
            habilitado = habilitado && sistema.listarLineas().size() > 0;
        }
        if (indice >= 4) {
            habilitado = habilitado && sistema.listarResultados().size() > 0;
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