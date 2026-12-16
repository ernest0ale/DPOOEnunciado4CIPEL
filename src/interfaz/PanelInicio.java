package interfaz;

import controladores.SistemaCipel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class PanelInicio extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final Navegador navegador;
    private final SistemaCipel sistema = SistemaCipel.getInstancia();

    public PanelInicio(final Navegador navegador) {
        this.navegador = navegador;
        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Estilo.FONDO);
        centro.add(crearTarjeta(), new GridBagConstraints());
        add(centro, BorderLayout.CENTER);
    }

    private JPanel crearTarjeta() {
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Estilo.FONDO_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_SUAVE),
                new EmptyBorder(28, 36, 28, 36)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 4, 0);

        JLabel titulo = new JLabel("Control de la actividad investigativa");
        titulo.setFont(Estilo.fuenteTitulo(Estilo.TITULO_GRANDE));
        titulo.setForeground(Estilo.TEXTO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        tarjeta.add(titulo, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 22, 0);
        JLabel subtitulo = new JLabel("Gestione investigadores, l\u00EDneas, resultados y cursos de posgrado.");
        subtitulo.setForeground(Estilo.TEXTO_SECUNDARIO);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        tarjeta.add(subtitulo, c);

        c.insets = new Insets(0, 0, 8, 0);
        c.gridwidth = 1;
        c.gridx = 0;
        c.gridy = 2;
        c.anchor = GridBagConstraints.WEST;
        JLabel lblRegistrar = new JLabel("Registrar");
        lblRegistrar.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
        lblRegistrar.setForeground(Estilo.TEXTO);
        tarjeta.add(lblRegistrar, c);

        c.gridx = 1;
        JLabel lblConsultar = new JLabel("Consultar");
        lblConsultar.setFont(Estilo.fuenteTitulo(Estilo.TITULO_SECCION));
        lblConsultar.setForeground(Estilo.TEXTO);
        tarjeta.add(lblConsultar, c);

        c.gridy = 3;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 8, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        JButton bRegistrar = Formularios.botonPrimario("Registrar datos");
        bRegistrar.setPreferredSize(new Dimension(220, 40));
        bRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PanelDatosManuales.reiniciar();
                navegador.mostrar(Navegador.datosManuales);
            }
        });
        tarjeta.add(bRegistrar, c);

        c.gridx = 1;
        c.insets = new Insets(0, 12, 8, 0);
        JButton bDatos = Formularios.botonPrimario("Ver datos");
        bDatos.setPreferredSize(new Dimension(220, 40));
        bDatos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(Navegador.listados, "los datos");
            }
        });
        tarjeta.add(bDatos, c);

        c.gridy = 4;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 24, 12);
        JButton bPrueba = Formularios.botonSecundario("Cargar datos de prueba");
        bPrueba.setPreferredSize(new Dimension(220, 40));
        bPrueba.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarDatosAutomaticamente();
            }
        });
        tarjeta.add(bPrueba, c);

        c.gridx = 1;
        c.insets = new Insets(0, 12, 24, 0);
        JButton bReportes = Formularios.botonSecundario("Ver reportes");
        bReportes.setPreferredSize(new Dimension(220, 40));
        bReportes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirSiHayDatos(Navegador.reportes, "los reportes");
            }
        });
        tarjeta.add(bReportes, c);

        c.gridy = 5;
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 0, 0);
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        JPanel pie = new JPanel();
        pie.setBackground(Estilo.FONDO_TARJETA);
        JButton bAyuda = Formularios.botonSecundario("Ayuda y Cr\u00E9ditos");
        bAyuda.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.mostrar(Navegador.ayuda);
            }
        });
        pie.add(bAyuda);
        JButton bSalir = Formularios.botonPeligro("Salir");
        bSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navegador.salir();
            }
        });
        pie.add(bSalir);
        tarjeta.add(pie, c);

        return tarjeta;
    }

    private void iniciarDatosAutomaticamente() {
        try {
            boolean continuar = true;
            if (sistema.hayDatos()) {
                int respuesta = Estilo.mostrarConfirmacion(this,
                        "Ya existen datos registrados. \u00BFDesea reemplazarlos por los datos de prueba?",
                        "Cargar datos de prueba");
                continuar = respuesta == JOptionPane.YES_OPTION;
            }
            if (continuar) {
                sistema.cargarDatosDePrueba();
                Estilo.mostrarMensaje(this, "Datos de prueba cargados correctamente.", "Aviso", false);
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    private void abrirSiHayDatos(String pantalla, String consulta) {
        try {
            if (sistema.hayDatos()) {
                navegador.mostrar(pantalla);
            } else {
                Estilo.mostrarMensaje(this,
                        "Debe iniciar los datos (manual o autom\u00E1ticamente) antes de consultar " + consulta + ".",
                        "Sin datos", false);
            }
        } catch (RuntimeException ex) {
            ManejadorErrores.mostrar(this, ex);
        }
    }

    @Override
    public String getTitulo() {
        return "";
    }

    @Override
    public void alMostrar() {
    }
}