package logica;


public class ParticipacionLinea {

    private Investigador investigador;
    private LineaInvestigacion linea;
    private String tema;

    public ParticipacionLinea(Investigador investigador, LineaInvestigacion linea, String tema) {
        setInvestigador(investigador);
        setLinea(linea);
        setTema(tema);
    }

    public Investigador getInvestigador() {
        return investigador;
    }

    public void setInvestigador(Investigador investigador) {
        if (investigador == null) {
            throw new ValidacionException("El investigador de la participación es obligatorio.");
        }
        this.investigador = investigador;
    }

    public LineaInvestigacion getLinea() {
        return linea;
    }

    public void setLinea(LineaInvestigacion linea) {
        if (linea == null) {
            throw new ValidacionException("La línea de la participación es obligatoria.");
        }
        this.linea = linea;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = Nombres.validar(tema, "tema de investigación");
    }

    @Override
    public String toString() {
        return investigador.getNombre() + " - " + tema;
    }
}