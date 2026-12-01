package controladores;

import java.util.ArrayList;
import logica.Departamento;
import logica.Docente;
import logica.EntidadNoEncontradaException;
import logica.Estudiante;
import logica.Facultad;
import logica.Investigador;
import logica.LineaInvestigacion;
import logica.MatriculaMaestria;
import logica.OperacionNoPermitidaException;
import logica.ParticipacionLinea;
import logica.PlanEstudiosMaestria;
import logica.SistemaCipel;
import logica.ValidacionException;

public class ServicioEstructura {

    private final SistemaCipel sistema;

    public ServicioEstructura() {
        this.sistema = SistemaCipel.getInstancia();
    }

    public Facultad crearFacultad(String nombre) {
        if (this.sistema.getFacultad() != null) {
            throw new OperacionNoPermitidaException("Ya existe la facultad \""
                    + this.sistema.getFacultad().getNombre() + "\". El sistema trabaja con una sola facultad.");
        }
        Facultad facultad = new Facultad(nombre);
        this.sistema.setFacultad(facultad);
        return facultad;
    }

    public Departamento crearDepartamento(String nombre) {
        Facultad facultad = this.sistema.exigirFacultad();
        Departamento departamento = new Departamento(nombre);
        facultad.agregarDepartamento(departamento);
        return departamento;
    }

    public void asignarDocenteADepartamento(Docente docente, Departamento departamento) {
        if (docente == null || departamento == null) {
            throw new ValidacionException("Docente y departamento son obligatorios.");
        }
        ArrayList<Departamento> departamentos = this.sistema.getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            if (departamentos.get(i) != departamento && departamentos.get(i).contieneDocente(docente)) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " ya pertenece al departamento " + departamentos.get(i).getNombre() + ".");
            }
        }
        departamento.agregarDocente(docente);
    }

    public void eliminarDepartamento(Departamento departamento) {
        if (departamento == null || !this.sistema.getDepartamentos().contains(departamento)) {
            throw new EntidadNoEncontradaException("El departamento no existe.");
        }
        if (!departamento.getDocentes().isEmpty()) {
            throw new OperacionNoPermitidaException("El departamento " + departamento.getNombre()
                    + " tiene docentes asignados y no puede eliminarse.");
        }
        this.sistema.getFacultad().eliminarDepartamento(departamento);
    }

    public LineaInvestigacion crearLinea(String nombre, Docente responsable) {
        Facultad facultad = this.sistema.exigirFacultad();
        if (responsable != null && !this.sistema.getDocentes().contains(responsable)) {
            throw new EntidadNoEncontradaException("El docente responsable no existe en el sistema.");
        }
        LineaInvestigacion linea = new LineaInvestigacion(nombre, responsable);
        facultad.agregarLinea(linea);
        return linea;
    }

    public ParticipacionLinea agregarParticipacion(Investigador investigador, LineaInvestigacion linea, String tema) {
        ParticipacionLinea participacion = new ParticipacionLinea(investigador, linea, tema);
        linea.agregarParticipacion(participacion);
        return participacion;
    }

    public void eliminarLinea(LineaInvestigacion linea) {
        if (linea == null || !this.sistema.getLineas().contains(linea)) {
            throw new EntidadNoEncontradaException("La línea no existe.");
        }
        this.sistema.getFacultad().eliminarLinea(linea);
    }

    public PlanEstudiosMaestria crearPlan(String nombre) {
        Facultad facultad = this.sistema.exigirFacultad();
        if (facultad.getPlan() != null) {
            throw new OperacionNoPermitidaException("La facultad ya tiene el plan de estudios \""
                    + facultad.getPlan().getNombre() + "\". Solo puede haber un plan.");
        }
        PlanEstudiosMaestria plan = new PlanEstudiosMaestria(nombre);
        facultad.setPlan(plan);
        return plan;
    }

    public void matricularDocenteEnPlan(Docente docente, PlanEstudiosMaestria plan) {
        if (docente == null || plan == null) {
            throw new ValidacionException("Docente y plan son obligatorios.");
        }
        plan.matricular(docente);
    }

    public void matricularDocenteEnMaestria(Docente docente) {
        if (this.sistema.getPlan() == null) {
            throw new OperacionNoPermitidaException("Debe crear primero el plan de estudios.");
        }
        matricularDocenteEnPlan(docente, this.sistema.getPlan());
    }

    public void eliminarMatriculaMaestria(MatriculaMaestria matricula) {
        if (matricula == null || this.sistema.getPlan() == null) {
            throw new ValidacionException("La matrícula y el plan son obligatorios.");
        }
        this.sistema.getPlan().eliminarMatricula(matricula);
    }

    public MatriculaMaestria buscarMatriculaMaestria(Docente docente) {
        MatriculaMaestria encontrada = null;
        if (this.sistema.getPlan() != null) {
            encontrada = this.sistema.getPlan().buscarMatricula(docente);
        }
        return encontrada;
    }

    public boolean hayDatos() {
        return this.sistema.hayDatos();
    }

    public ArrayList<MatriculaMaestria> listarMatriculasMaestria() {
        ArrayList<MatriculaMaestria> lista = new ArrayList<MatriculaMaestria>();
        if (this.sistema.getPlan() != null) {
            lista = this.sistema.getPlan().getMatriculas();
        }
        return lista;
    }

    public ArrayList<Estudiante> listarEstudiantes() {
        return this.sistema.getEstudiantes();
    }

    public ArrayList<Departamento> listarDepartamentos() {
        return this.sistema.getDepartamentos();
    }

    public ArrayList<LineaInvestigacion> listarLineas() {
        return this.sistema.getLineas();
    }
}
