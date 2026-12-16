package logica;

import java.util.ArrayList;

public class LineaInvestigacion {

    private String nombre;
    private Docente responsable;
    private ArrayList<ParticipacionLinea> participaciones;

    public LineaInvestigacion(String nombre, Docente responsable) {
        this.participaciones = new ArrayList<ParticipacionLinea>();
        setNombre(nombre);
        setResponsable(responsable);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Nombres.validar(nombre, "nombre de la l\u00EDnea");
    }

    public Docente getResponsable() {
        return responsable;
    }

    public void setResponsable(Docente responsable) {
        if (responsable == null) {
            throw new ValidacionException("El responsable de la l\u00EDnea es obligatorio.");
        }
        this.responsable = responsable;
    }

    public ArrayList<ParticipacionLinea> getParticipaciones() {
        return participaciones;
    }

    public void agregarParticipacion(ParticipacionLinea participacion) {
        if (participacion == null) {
            throw new ValidacionException("La participaci\u00F3n no puede ser nula.");
        }
        if (participacion.getLinea() != this) {
            throw new ValidacionException("La participaci\u00F3n no corresponde a esta l\u00EDnea.");
        }
        if (buscarParticipacion(participacion.getInvestigador()) != null) {
            throw new ValidacionException("El investigador ya participa en esta l\u00EDnea.");
        }
        this.participaciones.add(participacion);
    }

    public ParticipacionLinea buscarParticipacion(Investigador investigador) {
        ParticipacionLinea encontrada = null;
        for (int i = 0; i < participaciones.size() && encontrada == null; i++) {
            if (participaciones.get(i).getInvestigador().equals(investigador)) {
                encontrada = participaciones.get(i);
            }
        }
        return encontrada;
    }

    public ArrayList<Investigador> obtenerIntegrantes() {
        ArrayList<Investigador> integrantes = new ArrayList<Investigador>();
        for (int i = 0; i < participaciones.size(); i++) {
            integrantes.add(participaciones.get(i).getInvestigador());
        }
        return integrantes;
    }

    @Override
    public String toString() {
        return nombre;
    }
}