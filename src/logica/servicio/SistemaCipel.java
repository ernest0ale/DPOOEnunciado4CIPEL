package logica.servicio;

import java.util.ArrayList;
import logica.excepciones.OperacionNoPermitidaException;
import logica.modelo.curso.CursoPosgrado;
import logica.modelo.estructura.Departamento;
import logica.modelo.estructura.Facultad;
import logica.modelo.estructura.LineaInvestigacion;
import logica.modelo.estructura.PlanEstudiosMaestria;
import logica.modelo.investigador.Docente;
import logica.modelo.investigador.Estudiante;
import logica.modelo.investigador.Investigador;
import logica.modelo.resultado.ResultadoInvestigativo;

/**
 * Punto de acceso único (Singleton) a los datos del sistema. No guarda listas
 * propias: cada objeto vive en la colección de la clase que lo contiene según el
 * diagrama de clases (la Facultad contiene departamentos, estudiantes, líneas y
 * plan; el Departamento contiene docentes; el Plan contiene los cursos; cada
 * Investigador contiene sus resultados). Los métodos get de esta clase solo
 * consultan esa estructura.
 */
public class SistemaCipel {

    private static SistemaCipel instancia;

    private Facultad facultad;

    private SistemaCipel() {
        this.facultad = null;
    }

    public static SistemaCipel getInstancia() {
        if (instancia == null) {
            instancia = new SistemaCipel();
        }
        return instancia;
    }

    public Facultad getFacultad() {
        return facultad;
    }

    public void setFacultad(Facultad facultad) {
        this.facultad = facultad;
    }

    public Facultad exigirFacultad() {
        if (this.facultad == null) {
            throw new OperacionNoPermitidaException("Debe crear primero la facultad.");
        }
        return this.facultad;
    }

    public ArrayList<Departamento> getDepartamentos() {
        ArrayList<Departamento> lista = new ArrayList<Departamento>();
        if (this.facultad != null) {
            lista = this.facultad.getDepartamentos();
        }
        return lista;
    }

    public ArrayList<Docente> getDocentes() {
        ArrayList<Docente> lista = new ArrayList<Docente>();
        ArrayList<Departamento> departamentos = getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            ArrayList<Docente> docentes = departamentos.get(i).getDocentes();
            for (int j = 0; j < docentes.size(); j++) {
                lista.add(docentes.get(j));
            }
        }
        return lista;
    }

    public ArrayList<Estudiante> getEstudiantes() {
        ArrayList<Estudiante> lista = new ArrayList<Estudiante>();
        if (this.facultad != null) {
            lista = this.facultad.getEstudiantes();
        }
        return lista;
    }

    public ArrayList<LineaInvestigacion> getLineas() {
        ArrayList<LineaInvestigacion> lista = new ArrayList<LineaInvestigacion>();
        if (this.facultad != null) {
            lista = this.facultad.getLineas();
        }
        return lista;
    }

    public PlanEstudiosMaestria getPlan() {
        PlanEstudiosMaestria plan = null;
        if (this.facultad != null) {
            plan = this.facultad.getPlan();
        }
        return plan;
    }

    public ArrayList<CursoPosgrado> getCursos() {
        ArrayList<CursoPosgrado> lista = new ArrayList<CursoPosgrado>();
        PlanEstudiosMaestria plan = getPlan();
        if (plan != null) {
            lista = plan.getCursos();
        }
        return lista;
    }

    public ArrayList<ResultadoInvestigativo> getResultados() {
        ArrayList<ResultadoInvestigativo> lista = new ArrayList<ResultadoInvestigativo>();
        if (this.facultad != null) {
            ArrayList<Investigador> investigadores = this.facultad.obtenerInvestigadores();
            for (int i = 0; i < investigadores.size(); i++) {
                ArrayList<ResultadoInvestigativo> resultados = investigadores.get(i).getResultados();
                for (int j = 0; j < resultados.size(); j++) {
                    lista.add(resultados.get(j));
                }
            }
        }
        return lista;
    }

    public boolean hayDatos() {
        return this.facultad != null;
    }

    public void limpiar() {
        this.facultad = null;
    }
}
