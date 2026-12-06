package logica;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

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
    private PersistenciaTxt persistencia;
    private boolean guardadoAutomatico;

    private SistemaCipel() {
        this.facultad = null;
        this.persistencia = new PersistenciaTxt(Paths.get("datos", "cipel.txt"));
        this.guardadoAutomatico = true;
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

    public Path getRutaDatos() {
        return persistencia.getRuta();
    }

    public void setRutaDatos(Path ruta) {
        this.persistencia = new PersistenciaTxt(ruta);
    }

    public void setGuardadoAutomatico(boolean guardadoAutomatico) {
        this.guardadoAutomatico = guardadoAutomatico;
    }

    /** Guarda todos los datos en el archivo; los servicios lo invocan después de cada cambio. */
    public void guardar() {
        if (this.guardadoAutomatico && this.facultad != null) {
            persistencia.guardar(this.facultad);
        }
    }

    /**
     * Carga los datos guardados, si existen. Si el archivo está dañado conserva una copia
     * (.danado) y lanza PersistenciaException; el sistema queda sin datos.
     */
    public boolean cargar() {
        boolean cargado = false;
        try {
            Facultad guardada = persistencia.cargar();
            if (guardada != null) {
                this.facultad = guardada;
                cargado = true;
            }
        } catch (PersistenciaException e) {
            persistencia.respaldarArchivoDanado();
            throw new PersistenciaException(e.getMessage()
                    + " Se guard\u00F3 una copia del archivo (extensi\u00F3n .danado) y el programa inicia sin datos.", e);
        }
        return cargado;
    }
}
