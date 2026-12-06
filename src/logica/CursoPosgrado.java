package logica;

import java.util.ArrayList;

public class CursoPosgrado {

    private String tema;
    private String objetivos;
    private int creditos;
    private Docente profesor;
    private ArrayList<MatriculaCurso> matriculas;

    public CursoPosgrado(String tema, String objetivos, int creditos, Docente profesor) {
        this.matriculas = new ArrayList<MatriculaCurso>();
        setTema(tema);
        setObjetivos(objetivos);
        setCreditos(creditos);
        setProfesor(profesor);
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = Nombres.validar(tema, "nombre del curso");
    }

    public String getObjetivos() {
        return objetivos;
    }

    public void setObjetivos(String objetivos) {
        if (objetivos == null || objetivos.trim().isEmpty()) {
            throw new ValidacionException("Los objetivos del curso no pueden estar vac\u00EDos.");
        }
        this.objetivos = objetivos.trim();
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        if (creditos <= 0) {
            throw new ValidacionException("Los cr\u00E9ditos del curso deben ser mayores que cero.");
        }
        this.creditos = creditos;
    }

    public Docente getProfesor() {
        return profesor;
    }

    public void setProfesor(Docente profesor) {
        if (profesor == null) {
            throw new ValidacionException("El profesor del curso es obligatorio.");
        }
        if (!profesor.puedeImpartir()) {
            throw new OperacionNoPermitidaException("El profesor debe tener categor\u00EDa cient\u00EDfica Doctor.");
        }
        for (int i = 0; i < matriculas.size(); i++) {
            if (matriculas.get(i).getDocente().equals(profesor)) {
                throw new OperacionNoPermitidaException("El docente " + profesor.getNombre()
                        + " est\u00E1 matriculado en este curso y no puede ser su profesor.");
            }
        }
        this.profesor = profesor;
    }

    public ArrayList<MatriculaCurso> getMatriculas() {
        return matriculas;
    }

    public void agregarMatricula(MatriculaCurso matricula) {
        if (matricula == null) {
            throw new ValidacionException("La matr\u00EDcula no puede ser nula.");
        }
        if (matricula.getCurso() != this) {
            throw new ValidacionException("La matr\u00EDcula no corresponde a este curso.");
        }
        if (this.matriculas.contains(matricula)) {
            throw new ValidacionException("La matr\u00EDcula ya est\u00E1 registrada en el curso.");
        }
        validarMatriculaNoDuplicada(matricula);
        this.matriculas.add(matricula);
    }

    private void validarMatriculaNoDuplicada(MatriculaCurso matricula) {
        boolean mismoYear = false;
        boolean yaAprobo = false;
        for (int i = 0; i < matriculas.size(); i++) {
            MatriculaCurso existente = matriculas.get(i);
            if (existente.getDocente().equals(matricula.getDocente())) {
                if (existente.getYear() == matricula.getYear()) {
                    mismoYear = true;
                }
                if (existente.estaAprobado()) {
                    yaAprobo = true;
                }
            }
        }
        if (mismoYear) {
            throw new ValidacionException("El docente " + matricula.getDocente().getNombre()
                    + " ya est\u00E1 matriculado en este curso en el a\u00F1o " + matricula.getYear() + ".");
        }
        if (yaAprobo) {
            throw new OperacionNoPermitidaException("El docente " + matricula.getDocente().getNombre()
                    + " ya aprob\u00F3 el curso \"" + getTema() + "\" y no puede volver a matricularse.");
        }
    }

    public void eliminarMatricula(MatriculaCurso matricula) {
        if (matricula == null || !this.matriculas.contains(matricula)) {
            throw new EntidadNoEncontradaException("La matr\u00EDcula no pertenece al curso.");
        }
        this.matriculas.remove(matricula);
    }

    public boolean fueImpartido(int year) {
        boolean impartido = false;
        for (int i = 0; i < matriculas.size() && !impartido; i++) {
            if (matriculas.get(i).getYear() == year) {
                impartido = true;
            }
        }
        return impartido;
    }

    public int contarMatriculados(int year) {
        int total = 0;
        for (int i = 0; i < matriculas.size(); i++) {
            if (matriculas.get(i).getYear() == year) {
                total = total + 1;
            }
        }
        return total;
    }

    public int contarAprobados(int year) {
        int total = 0;
        for (int i = 0; i < matriculas.size(); i++) {
            MatriculaCurso m = matriculas.get(i);
            if (m.getYear() == year && m.estaAprobado()) {
                total = total + 1;
            }
        }
        return total;
    }

    public double calcularNotaPromedio(int year) {
        int suma = 0;
        int cantidad = 0;
        for (int i = 0; i < matriculas.size(); i++) {
            MatriculaCurso m = matriculas.get(i);
            if (m.getYear() == year && m.estaEvaluada()) {
                suma = suma + m.getNota();
                cantidad = cantidad + 1;
            }
        }
        double promedio = 0.0;
        if (cantidad > 0) {
            promedio = (double) suma / cantidad;
        }
        return promedio;
    }

    @Override
    public String toString() {
        return tema + " - " + profesor.getNombre() + " (" + creditos + " cr\u00E9ditos)";
    }
}