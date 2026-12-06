package controladores;

import java.util.ArrayList;
import logica.CursoPosgrado;
import logica.Docente;
import logica.EntidadNoEncontradaException;
import logica.MatriculaCurso;
import logica.OperacionNoPermitidaException;
import logica.PlanEstudiosMaestria;
import logica.SistemaCipel;
import logica.ValidacionException;

public class ServicioCurso {

    private final SistemaCipel sistema;

    public ServicioCurso() {
        this.sistema = SistemaCipel.getInstancia();
    }

    public CursoPosgrado crearCurso(String tema, String objetivos, int creditos, Docente profesor) {
        PlanEstudiosMaestria plan = this.sistema.getPlan();
        if (plan == null) {
            throw new OperacionNoPermitidaException("Debe crear primero el plan de estudios.");
        }
        if (profesor != null && !this.sistema.getDocentes().contains(profesor)) {
            throw new EntidadNoEncontradaException("El profesor no existe en el sistema.");
        }
        CursoPosgrado curso = new CursoPosgrado(tema, objetivos, creditos, profesor);
        plan.agregarCurso(curso);
        this.sistema.guardar();
        return curso;
    }

    public void modificarCurso(CursoPosgrado curso, String tema, String objetivos, int creditos, Docente profesor) {
        if (curso == null || !this.sistema.getCursos().contains(curso)) {
            throw new EntidadNoEncontradaException("El curso no existe.");
        }
        curso.setTema(tema);
        curso.setObjetivos(objetivos);
        curso.setCreditos(creditos);
        curso.setProfesor(profesor);
        this.sistema.guardar();
    }

    public void eliminarCurso(CursoPosgrado curso) {
        if (curso == null || !this.sistema.getCursos().contains(curso)) {
            throw new EntidadNoEncontradaException("El curso no existe.");
        }
        ArrayList<MatriculaCurso> matriculas = new ArrayList<MatriculaCurso>(curso.getMatriculas());
        for (int i = 0; i < matriculas.size(); i++) {
            matriculas.get(i).getDocente().getMatriculas().remove(matriculas.get(i));
        }
        this.sistema.getPlan().eliminarCurso(curso);
        this.sistema.guardar();
    }

    public MatriculaCurso matricularDocenteEnCurso(Docente docente, CursoPosgrado curso, int year) {
        validarMatriculacion(docente, curso);
        MatriculaCurso matricula = new MatriculaCurso(docente, curso, year);
        registrarMatricula(matricula);
        this.sistema.guardar();
        return matricula;
    }

    public MatriculaCurso matricularDocenteEnCurso(Docente docente, CursoPosgrado curso, int year, int nota) {
        validarMatriculacion(docente, curso);
        MatriculaCurso matricula = new MatriculaCurso(docente, curso, year, nota);
        registrarMatricula(matricula);
        this.sistema.guardar();
        return matricula;
    }

    private void validarMatriculacion(Docente docente, CursoPosgrado curso) {
        if (docente == null || curso == null) {
            throw new ValidacionException("Docente y curso son obligatorios.");
        }
        if (docente.equals(curso.getProfesor())) {
            throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                    + " es el profesor a cargo del curso \"" + curso.getTema()
                    + "\" y no puede matricularse en \u00E9l.");
        }
    }

    private void registrarMatricula(MatriculaCurso matricula) {
        matricula.getCurso().agregarMatricula(matricula);
        matricula.getDocente().agregarMatricula(matricula);
    }

    public void emitirNota(Docente profesor, MatriculaCurso matricula, int nota) {
        if (profesor == null || matricula == null) {
            throw new ValidacionException("Profesor y matr\u00EDcula son obligatorios.");
        }
        profesor.emitirNota(matricula, nota);
        this.sistema.guardar();
    }

    public void eliminarMatricula(MatriculaCurso matricula) {
        if (matricula == null) {
            throw new ValidacionException("La matr\u00EDcula es obligatoria.");
        }
        matricula.getDocente().getMatriculas().remove(matricula);
        matricula.getCurso().eliminarMatricula(matricula);
        this.sistema.guardar();
    }

    public ArrayList<CursoPosgrado> listarCursos() {
        return this.sistema.getCursos();
    }

    public ArrayList<CursoPosgrado> listarCursosImpartidosPor(Docente docente, int year) {
        ArrayList<CursoPosgrado> lista = new ArrayList<CursoPosgrado>();
        ArrayList<CursoPosgrado> cursos = this.sistema.getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoPosgrado curso = cursos.get(i);
            if (curso.getProfesor() != null && curso.getProfesor().equals(docente)
                    && curso.fueImpartido(year)) {
                lista.add(curso);
            }
        }
        return lista;
    }

    public PlanEstudiosMaestria getPlan() {
        return this.sistema.getPlan();
    }
}