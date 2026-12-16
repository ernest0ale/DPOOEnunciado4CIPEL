package interfaz;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class PanelLinea extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final Estilo.PaginadorOscuro paginador;
    private final JPanel[] paginas;

    public PanelLinea(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        String[] titulos = {
            "Crear l\u00EDnea de investigaci\u00F3n",
            "Participantes de la l\u00EDnea"
        };
        paginas = new JPanel[] {
            new PestanaCrearLinea(),
            new PestanaParticipantes()
        };
        paginador = Estilo.crearPaginador(titulos, paginas);
        add(paginador, BorderLayout.CENTER);

        for (int i = 0; i < paginas.length; i++) {
            Formularios.agregarVolverAlInicioAlLadoDelPrincipal(paginas[i], navegador);
        }
    }

    @Override
    public String getTitulo() {
        return "L\u00EDneas de investigaci\u00F3n: crear y a\u00F1adir participantes";
    }

    @Override
    public void alMostrar() {
        paginador.actualizarPaginaActual();
    }
}