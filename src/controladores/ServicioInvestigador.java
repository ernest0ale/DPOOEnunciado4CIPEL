package controladores;

import java.util.ArrayList;
import logica.Nombres;
import logica.CategoriaCientifica;
import logica.CategoriaDocente;
import logica.CursoPosgrado;
import logica.Departamento;
import logica.Docente;
import logica.EntidadNoEncontradaException;
import logica.Estudiante;
import logica.Investigador;
import logica.LineaInvestigacion;
import logica.MatriculaCurso;
import logica.MatriculaMaestria;
import logica.OperacionNoPermitidaException;
import logica.PlanEstudiosMaestria;
import logica.ParticipacionLinea;
import logica.SistemaCipel;
import logica.ValidacionException;

public class ServicioInvestigador {

    private final SistemaCipel sistema;

    public ServicioInvestigador() {
        this.sistema = SistemaCipel.getInstancia();
    }

    public Docente crearDocente(String nombre, String ci, String categoriaDocente,
                                String categoriaCientifica, Departamento departamento) {
        this.sistema.exigirFacultad();
        if (departamento == null || !this.sistema.getDepartamentos().contains(departamento)) {
            throw new ValidacionException("El docente debe pertenecer a un departamento existente.");
        }
        validarCiUnico(ci, null);
        Docente docente = new Docente(nombre, ci,
                CategoriaDocente.valueOf(categoriaDocente),
                CategoriaCientifica.valueOf(categoriaCientifica));
        departamento.agregarDocente(docente);
        this.sistema.guardar();
        return docente;
    }

    public Estudiante crearEstudiante(String nombre, String ci) {
        this.sistema.exigirFacultad();
        validarCiUnico(ci, null);
        Estudiante estudiante = new Estudiante(nombre, ci);
        this.sistema.getFacultad().agregarEstudiante(estudiante);
        this.sistema.guardar();
        return estudiante;
    }

    public void modificarDocente(Docente docente, String nombre, String ci, String categoriaDocente,
    		String categoriaCientifica) {
    	boolean valido = docente != null && this.sistema.getDocentes().contains(docente);
    	if (!valido) {
    		throw new EntidadNoEncontradaException("El docente no existe en el sistema.");
    	}
    	String nombreLimpio = Nombres.validar(nombre, "nombre del investigador");
    	if (ci == null || ci.trim().isEmpty()) {
    		throw new ValidacionException("El CI del investigador no puede estar vac\u00EDo.");
    	}
    	String ciLimpio = ci.trim();
    	if (!ciLimpio.matches("\\d{11}")) {
    		throw new ValidacionException("El CI debe tener 11 d\u00EDgitos num\u00E9ricos.");
    	}
    	validarCiUnico(ciLimpio, docente);
    	CategoriaDocente catDoc = CategoriaDocente.valueOf(categoriaDocente);
    	CategoriaCientifica catCie = CategoriaCientifica.valueOf(categoriaCientifica);
    	docente.setNombre(nombreLimpio);
    	docente.setCi(ciLimpio);
    	docente.setCategoriaDocente(catDoc);
    	docente.setCategoriaCientifica(catCie);
    	this.sistema.guardar();
    }

    public void modificarEstudiante(Estudiante estudiante, String nombre, String ci) {
        boolean valido = estudiante != null && this.sistema.getEstudiantes().contains(estudiante);
        if (!valido) {
            throw new EntidadNoEncontradaException("El estudiante no existe en el sistema.");
        }
        String nombreLimpio = Nombres.validar(nombre, "nombre del investigador");
        if (ci == null || ci.trim().isEmpty()) {
            throw new ValidacionException("El CI del investigador no puede estar vac\u00EDo.");
        }
        String ciLimpio = ci.trim();
        if (!ciLimpio.matches("\\d{11}")) {
            throw new ValidacionException("El CI debe tener 11 d\u00EDgitos num\u00E9ricos.");
        }
        validarCiUnico(ciLimpio, estudiante);
        estudiante.setNombre(nombreLimpio);
        estudiante.setCi(ciLimpio);
        this.sistema.guardar();
    }

    public void eliminarDocente(Docente docente) {
        if (docente == null || !this.sistema.getDocentes().contains(docente)) {
            throw new EntidadNoEncontradaException("El docente no existe en el sistema.");
        }
        validarQueNoTengaResponsabilidades(docente);
        retirarDeLineas(docente);
        retirarDeCursosYMaestria(docente);
        ArrayList<Departamento> departamentos = this.sistema.getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            if (departamentos.get(i).contieneDocente(docente)) {
                departamentos.get(i).eliminarDocente(docente);
            }
        }
        this.sistema.guardar();
    }

    public void eliminarEstudiante(Estudiante estudiante) {
        if (estudiante == null || !this.sistema.getEstudiantes().contains(estudiante)) {
            throw new EntidadNoEncontradaException("El estudiante no existe en el sistema.");
        }
        retirarDeLineas(estudiante);
        this.sistema.getFacultad().eliminarEstudiante(estudiante);
        this.sistema.guardar();
    }

    private void validarQueNoTengaResponsabilidades(Docente docente) {
        ArrayList<CursoPosgrado> cursos = this.sistema.getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            if (docente.equals(cursos.get(i).getProfesor())) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " imparte el curso \"" + cursos.get(i).getTema() + "\" y no puede eliminarse.");
            }
        }
        ArrayList<LineaInvestigacion> lineas = this.sistema.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            if (docente.equals(lineas.get(i).getResponsable())) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " es responsable de la l\u00EDnea \"" + lineas.get(i).getNombre() + "\" y no puede eliminarse.");
            }
        }
    }

    private void retirarDeLineas(Investigador investigador) {
        ArrayList<LineaInvestigacion> lineas = this.sistema.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            ParticipacionLinea p = lineas.get(i).buscarParticipacion(investigador);
            if (p != null) {
                lineas.get(i).getParticipaciones().remove(p);
            }
        }
    }

    private void retirarDeCursosYMaestria(Docente docente) {
        ArrayList<MatriculaCurso> matriculas = new ArrayList<MatriculaCurso>(docente.getMatriculas());
        for (int i = 0; i < matriculas.size(); i++) {
            matriculas.get(i).getCurso().eliminarMatricula(matriculas.get(i));
        }
        docente.getMatriculas().clear();
        PlanEstudiosMaestria plan = this.sistema.getPlan();
        if (plan != null) {
            MatriculaMaestria matricula = plan.buscarMatricula(docente);
            if (matricula != null) {
                plan.eliminarMatricula(matricula);
            }
        }
    }

    private void validarCiUnico(String ci, Investigador excepto) {
        if (ci != null) {
            ArrayList<Investigador> lista = listarInvestigadores();
            for (int i = 0; i < lista.size(); i++) {
                if (lista.get(i) != excepto && ci.trim().equals(lista.get(i).getCi())) {
                    throw new ValidacionException("Ya existe un investigador con ese CI.");
                }
            }
        }
    }

    public Docente buscarDocentePorCi(String ci) {
        Docente encontrado = null;
        ArrayList<Docente> docentes = this.sistema.getDocentes();
        for (int i = 0; i < docentes.size() && encontrado == null; i++) {
            if (docentes.get(i).getCi().equals(ci)) {
                encontrado = docentes.get(i);
            }
        }
        return encontrado;
    }

    public Estudiante buscarEstudiantePorCi(String ci) {
        Estudiante encontrado = null;
        ArrayList<Estudiante> estudiantes = this.sistema.getEstudiantes();
        for (int i = 0; i < estudiantes.size() && encontrado == null; i++) {
            if (estudiantes.get(i).getCi().equals(ci)) {
                encontrado = estudiantes.get(i);
            }
        }
        return encontrado;
    }

    public ArrayList<Investigador> listarInvestigadores() {
        ArrayList<Investigador> lista = new ArrayList<Investigador>();
        ArrayList<Docente> docentes = this.sistema.getDocentes();
        for (int i = 0; i < docentes.size(); i++) {
            lista.add(docentes.get(i));
        }
        ArrayList<Estudiante> estudiantes = this.sistema.getEstudiantes();
        for (int i = 0; i < estudiantes.size(); i++) {
            lista.add(estudiantes.get(i));
        }
        return lista;
    }
    
    public ArrayList<Docente> listarDocentes() {
        return this.sistema.getDocentes();
    }

    public void validarDoctor(Docente docente) {
        if (docente == null || !docente.puedeImpartir()) {
            throw new ValidacionException("El docente debe tener categor\u00EDa cient\u00EDfica Doctor.");
        }
    }
}
