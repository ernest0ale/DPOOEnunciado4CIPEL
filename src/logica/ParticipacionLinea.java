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
            throw new ValidacionException("El investigador de la participaci\u00F3n es obligatorio.");
        }
        this.investigador = investigador;
    }

    public LineaInvestigacion getLinea() {
        return linea;
    }

    public void setLinea(LineaInvestigacion linea) {
        if (linea == null) {
            throw new ValidacionException("La l\u00EDnea de la participaci\u00F3n es obligatoria.");
        }
        this.linea = linea;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = Nombres.validar(tema, "tema de investigaci\u00F3n");
    }

    @Override
    public String toString() {
        return investigador.getNombre() + " - " + tema;
    }
}