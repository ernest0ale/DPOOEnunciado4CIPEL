package controladores;

import java.util.ArrayList;
import logica.Nombres;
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
        boolean valido = curso != null && this.sistema.getCursos().contains(curso);
        if (!valido) {
            throw new EntidadNoEncontradaException("El curso no existe.");
        }
        String temaLimpio = Nombres.validar(tema, "nombre del curso");
        if (objetivos == null || objetivos.trim().isEmpty()) {
            throw new ValidacionException("Los objetivos del curso no pueden estar vac\u00EDos.");
        }
        if (creditos <= 0) {
            throw new ValidacionException("Los cr\u00E9ditos del curso deben ser mayores que cero.");
        }
        if (profesor == null) {
            throw new ValidacionException("El profesor del curso es obligatorio.");
        }
        if (!profesor.puedeImpartir()) {
            throw new OperacionNoPermitidaException("El profesor debe tener categor\u00EDa cient\u00EDfica Doctor.");
        }
        boolean profesorMatriculado = false;
        for (int i = 0; i < curso.getMatriculas().size() && !profesorMatriculado; i++) {
            if (curso.getMatriculas().get(i).getDocente().equals(profesor)) {
                profesorMatriculado = true;
            }
        }
        if (profesorMatriculado) {
            throw new OperacionNoPermitidaException("El docente " + profesor.getNombre()
                    + " est\u00E1 matriculado en este curso y no puede ser su profesor.");
        }
        curso.setTema(temaLimpio);
        curso.setObjetivos(objetivos.trim());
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