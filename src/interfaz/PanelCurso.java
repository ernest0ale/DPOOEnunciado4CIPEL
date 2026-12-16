package interfaz;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class PanelCurso extends JPanel implements Pantalla {

    private static final long serialVersionUID = 1L;

    private final Estilo.PaginadorOscuro paginador;
    private final JPanel[] paginas;

    public PanelCurso(final Navegador navegador) {
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setLayout(new BorderLayout(0, 10));

        String[] titulos = {
            "Crear curso de posgrado",
            "Matr\u00EDcula en curso",
            "Asignar notas"
        };
        paginas = new JPanel[] {
            new PestanaCrearCurso(),
            new PestanaMatricula(),
            new PestanaNotas()
        };
        paginador = Estilo.crearPaginador(titulos, paginas);
        add(paginador, BorderLayout.CENTER);

        for (int i = 0; i < paginas.length; i++) {
            Formularios.agregarVolverAlInicioAlLadoDelPrincipal(paginas[i], navegador);
        }
    }

    @Override
    public String getTitulo() {
        return "Cursos de posgrado: crear, matricular y asignar notas";
    }

    @Override
    public void alMostrar() {
        paginador.actualizarPaginaActual();
    }
}