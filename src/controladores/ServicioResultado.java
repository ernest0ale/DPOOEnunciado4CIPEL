package controladores;

import java.time.LocalDate;
import java.util.ArrayList;

import logica.Articulo;
import logica.CapituloLibro;
import logica.EntidadNoEncontradaException;
import logica.GrupoImpacto;
import logica.Investigador;
import logica.Ponencia;
import logica.ResultadoInvestigativo;
import logica.SistemaCipel;
import logica.ValidacionException;

public class ServicioResultado {

    private final SistemaCipel sistema;

    public ServicioResultado() {
        this.sistema = SistemaCipel.getInstancia();
    }

    public Articulo crearArticulo(Investigador investigador, String titulo, int year, int numero,
                                  int volumen, String paginas, GrupoImpacto grupo) {
        validarInvestigador(investigador);
        Articulo articulo = new Articulo(titulo, year, numero, volumen, paginas, grupo);
        investigador.agregarResultado(articulo);
        this.sistema.guardar();
        return articulo;
    }

    public CapituloLibro crearCapitulo(Investigador investigador, String titulo, int year,
                                       ArrayList<String> autores, String editores, String editorial,
                                       String issn, String nombreLibro, int volumen) {
        validarInvestigador(investigador);
        if (autores == null || autores.isEmpty()) {
            throw new ValidacionException("El cap\u00EDtulo debe tener al menos un autor.");
        }
        CapituloLibro capitulo = new CapituloLibro(titulo, year, editores, editorial, issn, nombreLibro, volumen);
        for (int i = 0; i < autores.size(); i++) {
            capitulo.agregarAutor(autores.get(i));
        }
        investigador.agregarResultado(capitulo);
        this.sistema.guardar();
        return capitulo;
    }

    public Ponencia crearPonencia(Investigador investigador, String titulo, int year, String lugar,
                                  LocalDate fecha, String isbn) {
        validarInvestigador(investigador);
        Ponencia ponencia = new Ponencia(titulo, year, lugar, fecha, isbn);
        investigador.agregarResultado(ponencia);
        this.sistema.guardar();
        return ponencia;
    }

    private void validarInvestigador(Investigador investigador) {
        if (investigador == null) {
            throw new ValidacionException("El investigador es obligatorio.");
        }
    }

    public void eliminarResultado(Investigador investigador, ResultadoInvestigativo resultado) {
        if (investigador == null || resultado == null
                || !investigador.getResultados().contains(resultado)) {
            throw new EntidadNoEncontradaException("El resultado no pertenece al investigador.");
        }
        investigador.getResultados().remove(resultado);
        this.sistema.guardar();
    }

    public ArrayList<ResultadoInvestigativo> listarResultados() {
        return this.sistema.getResultados();
    }

    public ArrayList<ResultadoInvestigativo> listarPorInvestigador(Investigador investigador) {
        ArrayList<ResultadoInvestigativo> lista = new ArrayList<ResultadoInvestigativo>();
        if (investigador != null) {
            lista = investigador.getResultados();
        }
        return lista;
    }
}
