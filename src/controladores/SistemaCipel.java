package controladores;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;

import logica.Articulo;
import logica.CapituloLibro;
import logica.CategoriaCientifica;
import logica.CategoriaDocente;
import logica.CursoPosgrado;
import logica.Departamento;
import logica.Docente;
import logica.EntidadNoEncontradaException;
import logica.Estudiante;
import logica.Facultad;
import logica.GrupoImpacto;
import logica.Investigador;
import logica.LineaInvestigacion;
import logica.MatriculaCurso;
import logica.MatriculaMaestria;
import logica.Nombres;
import logica.OperacionNoPermitidaException;
import logica.ParticipacionLinea;
import logica.PersistenciaException;
import logica.PersistenciaTxt;
import logica.PlanEstudiosMaestria;
import logica.Ponencia;
import logica.ResultadoInvestigativo;
import logica.ValidacionException;

/*
    Punto de acceso único (Singleton) a los datos y a las operaciones del sistema.
    Conserva la facultad, de la que cuelga toda la información, y coordina la
    ejecución de las acciones que le piden las pantallas: valida las reglas que
    relacionan varios objetos, invoca a las clases del dominio, guarda los datos
    y devuelve los resultados o lanza las excepciones correspondientes.

    El constructor es privado y la instancia se obtiene con getInstancia(); de
    ese modo todos los que usen el sistema ven los mismos datos.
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

    // =========================================================================
    // SINGLETON
    // =========================================================================

    public static SistemaCipel getInstancia() {
        if (instancia == null) {
            instancia = new SistemaCipel();
        }
        return instancia;
    }

    // =========================================================================
    // ACCESO A LA FACULTAD Y A LAS COLECCIONES
    // =========================================================================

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

    public void guardar() {
        if (this.guardadoAutomatico && this.facultad != null) {
            persistencia.guardar(this.facultad);
        }
    }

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

    // =========================================================================
    // ESTRUCTURA: facultad, departamentos, l\u00EDneas, plan, matr\u00EDcula maestr\u00EDa
    // =========================================================================

    public Facultad crearFacultad(String nombre) {
        if (this.facultad != null) {
            throw new OperacionNoPermitidaException("Ya existe la facultad \""
                    + this.facultad.getNombre() + "\". El sistema trabaja con una sola facultad.");
        }
        Facultad nueva = new Facultad(nombre);
        this.facultad = nueva;
        this.guardar();
        return nueva;
    }

    public Departamento crearDepartamento(String nombre) {
        Facultad f = this.exigirFacultad();
        Departamento departamento = new Departamento(nombre);
        f.agregarDepartamento(departamento);
        this.guardar();
        return departamento;
    }

    public void asignarDocenteADepartamento(Docente docente, Departamento departamento) {
        if (docente == null || departamento == null) {
            throw new ValidacionException("Docente y departamento son obligatorios.");
        }
        ArrayList<Departamento> departamentos = getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            if (departamentos.get(i) != departamento && departamentos.get(i).contieneDocente(docente)) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " ya pertenece al departamento " + departamentos.get(i).getNombre() + ".");
            }
        }
        departamento.agregarDocente(docente);
        this.guardar();
    }

    public void eliminarDepartamento(Departamento departamento) {
        if (departamento == null || !getDepartamentos().contains(departamento)) {
            throw new EntidadNoEncontradaException("El departamento no existe.");
        }
        if (!departamento.getDocentes().isEmpty()) {
            throw new OperacionNoPermitidaException("El departamento " + departamento.getNombre()
                    + " tiene docentes asignados y no puede eliminarse.");
        }
        this.exigirFacultad().eliminarDepartamento(departamento);
        this.guardar();
    }

    public LineaInvestigacion crearLinea(String nombre, Docente responsable) {
        Facultad f = this.exigirFacultad();
        if (responsable != null && !getDocentes().contains(responsable)) {
            throw new EntidadNoEncontradaException("El docente responsable no existe en el sistema.");
        }
        LineaInvestigacion linea = new LineaInvestigacion(nombre, responsable);
        f.agregarLinea(linea);
        this.guardar();
        return linea;
    }

    public ParticipacionLinea agregarParticipacion(Investigador investigador, LineaInvestigacion linea, String tema) {
        ParticipacionLinea participacion = new ParticipacionLinea(investigador, linea, tema);
        linea.agregarParticipacion(participacion);
        this.guardar();
        return participacion;
    }

    public void eliminarLinea(LineaInvestigacion linea) {
        if (linea == null || !getLineas().contains(linea)) {
            throw new EntidadNoEncontradaException("La l\u00EDnea no existe.");
        }
        this.exigirFacultad().eliminarLinea(linea);
        this.guardar();
    }

    public PlanEstudiosMaestria crearPlan(String nombre) {
        Facultad f = this.exigirFacultad();
        if (f.getPlan() != null) {
            throw new OperacionNoPermitidaException("La facultad ya tiene el plan de estudios \""
                    + f.getPlan().getNombre() + "\". Solo puede haber un plan.");
        }
        PlanEstudiosMaestria plan = new PlanEstudiosMaestria(nombre);
        f.setPlan(plan);
        this.guardar();
        return plan;
    }

    public void matricularDocenteEnPlan(Docente docente, PlanEstudiosMaestria plan) {
        if (docente == null || plan == null) {
            throw new ValidacionException("Docente y plan son obligatorios.");
        }
        plan.matricular(docente);
        this.guardar();
    }

    public void matricularDocenteEnMaestria(Docente docente) {
        if (getPlan() == null) {
            throw new OperacionNoPermitidaException("Debe crear primero el plan de estudios.");
        }
        matricularDocenteEnPlan(docente, getPlan());
    }

    public void eliminarMatriculaMaestria(MatriculaMaestria matricula) {
        if (matricula == null || getPlan() == null) {
            throw new ValidacionException("La matr\u00EDcula y el plan son obligatorios.");
        }
        getPlan().eliminarMatricula(matricula);
        this.guardar();
    }

    public MatriculaMaestria buscarMatriculaMaestria(Docente docente) {
        MatriculaMaestria encontrada = null;
        if (getPlan() != null) {
            encontrada = getPlan().buscarMatricula(docente);
        }
        return encontrada;
    }

    public boolean hayPlan() {
        return getPlan() != null;
    }

    public ArrayList<MatriculaMaestria> listarMatriculasMaestria() {
        ArrayList<MatriculaMaestria> lista = new ArrayList<MatriculaMaestria>();
        if (getPlan() != null) {
            lista = getPlan().getMatriculas();
        }
        return lista;
    }

    public ArrayList<Estudiante> listarEstudiantes() {
        return getEstudiantes();
    }

    public ArrayList<Departamento> listarDepartamentos() {
        return getDepartamentos();
    }

    public ArrayList<LineaInvestigacion> listarLineas() {
        return getLineas();
    }

    // =========================================================================
    // INVESTIGADORES: docentes y estudiantes
    // =========================================================================

    public Docente crearDocente(String nombre, String ci, String categoriaDocente,
                                String categoriaCientifica, Departamento departamento) {
        this.exigirFacultad();
        if (departamento == null || !getDepartamentos().contains(departamento)) {
            throw new ValidacionException("El docente debe pertenecer a un departamento existente.");
        }
        validarCiUnico(ci, null);
        Docente docente = new Docente(nombre, ci,
                CategoriaDocente.valueOf(categoriaDocente),
                CategoriaCientifica.valueOf(categoriaCientifica));
        departamento.agregarDocente(docente);
        this.guardar();
        return docente;
    }

    public Estudiante crearEstudiante(String nombre, String ci) {
        this.exigirFacultad();
        validarCiUnico(ci, null);
        Estudiante estudiante = new Estudiante(nombre, ci);
        this.exigirFacultad().agregarEstudiante(estudiante);
        this.guardar();
        return estudiante;
    }

    public void modificarDocente(Docente docente, String nombre, String ci, String categoriaDocente,
                                 String categoriaCientifica) {
        boolean valido = docente != null && getDocentes().contains(docente);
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
        this.guardar();
    }

    public void modificarEstudiante(Estudiante estudiante, String nombre, String ci) {
        boolean valido = estudiante != null && getEstudiantes().contains(estudiante);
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
        this.guardar();
    }

    public void eliminarDocente(Docente docente) {
        if (docente == null || !getDocentes().contains(docente)) {
            throw new EntidadNoEncontradaException("El docente no existe en el sistema.");
        }
        validarQueNoTengaResponsabilidades(docente);
        retirarDeLineas(docente);
        retirarDeCursosYMaestria(docente);
        ArrayList<Departamento> departamentos = getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            if (departamentos.get(i).contieneDocente(docente)) {
                departamentos.get(i).eliminarDocente(docente);
            }
        }
        this.guardar();
    }

    public void eliminarEstudiante(Estudiante estudiante) {
        if (estudiante == null || !getEstudiantes().contains(estudiante)) {
            throw new EntidadNoEncontradaException("El estudiante no existe en el sistema.");
        }
        retirarDeLineas(estudiante);
        this.exigirFacultad().eliminarEstudiante(estudiante);
        this.guardar();
    }

    private void validarQueNoTengaResponsabilidades(Docente docente) {
        ArrayList<CursoPosgrado> cursos = getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            if (docente.equals(cursos.get(i).getProfesor())) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " imparte el curso \"" + cursos.get(i).getTema() + "\" y no puede eliminarse.");
            }
        }
        ArrayList<LineaInvestigacion> lineas = getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            if (docente.equals(lineas.get(i).getResponsable())) {
                throw new OperacionNoPermitidaException("El docente " + docente.getNombre()
                        + " es responsable de la l\u00EDnea \"" + lineas.get(i).getNombre() + "\" y no puede eliminarse.");
            }
        }
    }

    private void retirarDeLineas(Investigador investigador) {
        ArrayList<LineaInvestigacion> lineas = getLineas();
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
        PlanEstudiosMaestria plan = getPlan();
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
        ArrayList<Docente> docentes = getDocentes();
        for (int i = 0; i < docentes.size() && encontrado == null; i++) {
            if (docentes.get(i).getCi().equals(ci)) {
                encontrado = docentes.get(i);
            }
        }
        return encontrado;
    }

    public Estudiante buscarEstudiantePorCi(String ci) {
        Estudiante encontrado = null;
        ArrayList<Estudiante> estudiantes = getEstudiantes();
        for (int i = 0; i < estudiantes.size() && encontrado == null; i++) {
            if (estudiantes.get(i).getCi().equals(ci)) {
                encontrado = estudiantes.get(i);
            }
        }
        return encontrado;
    }

    public ArrayList<Investigador> listarInvestigadores() {
        ArrayList<Investigador> lista = new ArrayList<Investigador>();
        ArrayList<Docente> docentes = getDocentes();
        for (int i = 0; i < docentes.size(); i++) {
            lista.add(docentes.get(i));
        }
        ArrayList<Estudiante> estudiantes = getEstudiantes();
        for (int i = 0; i < estudiantes.size(); i++) {
            lista.add(estudiantes.get(i));
        }
        return lista;
    }

    public ArrayList<Docente> listarDocentes() {
        return getDocentes();
    }

    public void validarDoctor(Docente docente) {
        if (docente == null || !docente.puedeImpartir()) {
            throw new ValidacionException("El docente debe tener categor\u00EDa cient\u00EDfica Doctor.");
        }
    }

    // =========================================================================
    // CURSOS DE POSGRADO
    // =========================================================================

    public CursoPosgrado crearCurso(String tema, String objetivos, int creditos, Docente profesor) {
        PlanEstudiosMaestria plan = getPlan();
        if (plan == null) {
            throw new OperacionNoPermitidaException("Debe crear primero el plan de estudios.");
        }
        if (profesor != null && !getDocentes().contains(profesor)) {
            throw new EntidadNoEncontradaException("El profesor no existe en el sistema.");
        }
        CursoPosgrado curso = new CursoPosgrado(tema, objetivos, creditos, profesor);
        plan.agregarCurso(curso);
        this.guardar();
        return curso;
    }

    public void modificarCurso(CursoPosgrado curso, String tema, String objetivos, int creditos, Docente profesor) {
        boolean valido = curso != null && getCursos().contains(curso);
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
        this.guardar();
    }

    public void eliminarCurso(CursoPosgrado curso) {
        if (curso == null || !getCursos().contains(curso)) {
            throw new EntidadNoEncontradaException("El curso no existe.");
        }
        ArrayList<MatriculaCurso> matriculas = new ArrayList<MatriculaCurso>(curso.getMatriculas());
        for (int i = 0; i < matriculas.size(); i++) {
            matriculas.get(i).getDocente().getMatriculas().remove(matriculas.get(i));
        }
        getPlan().eliminarCurso(curso);
        this.guardar();
    }

    public MatriculaCurso matricularDocenteEnCurso(Docente docente, CursoPosgrado curso, int year) {
        validarMatriculacion(docente, curso);
        MatriculaCurso matricula = new MatriculaCurso(docente, curso, year);
        registrarMatricula(matricula);
        this.guardar();
        return matricula;
    }

    public MatriculaCurso matricularDocenteEnCurso(Docente docente, CursoPosgrado curso, int year, int nota) {
        validarMatriculacion(docente, curso);
        MatriculaCurso matricula = new MatriculaCurso(docente, curso, year, nota);
        registrarMatricula(matricula);
        this.guardar();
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
        this.guardar();
    }

    public void eliminarMatricula(MatriculaCurso matricula) {
        if (matricula == null) {
            throw new ValidacionException("La matr\u00EDcula es obligatoria.");
        }
        matricula.getDocente().getMatriculas().remove(matricula);
        matricula.getCurso().eliminarMatricula(matricula);
        this.guardar();
    }

    public ArrayList<CursoPosgrado> listarCursos() {
        return getCursos();
    }

    public ArrayList<CursoPosgrado> listarCursosImpartidosPor(Docente docente, int year) {
        ArrayList<CursoPosgrado> lista = new ArrayList<CursoPosgrado>();
        ArrayList<CursoPosgrado> cursos = getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoPosgrado curso = cursos.get(i);
            if (curso.getProfesor() != null && curso.getProfesor().equals(docente)
                    && curso.fueImpartido(year)) {
                lista.add(curso);
            }
        }
        return lista;
    }

    // =========================================================================
    // RESULTADOS INVESTIGATIVOS
    // =========================================================================

    public Articulo crearArticulo(Investigador investigador, String titulo, int year, int numero,
                                  int volumen, String paginas, GrupoImpacto grupo) {
        validarInvestigador(investigador);
        Articulo articulo = new Articulo(titulo, year, numero, volumen, paginas, grupo);
        investigador.agregarResultado(articulo);
        this.guardar();
        return articulo;
    }

    public CapituloLibro crearCapitulo(Investigador investigador, String titulo, int year,
                                       ArrayList<String> autores, String editores, String editorial,
                                       String issn, String nombreLibro, int volumen) {
        validarInvestigador(investigador);
        if (autores == null || autores.isEmpty()) {
            throw new ValidacionException("El cap\u00EDtulo debe tener al menos un autor.");
        }
        CapituloLibro capitulo = new CapituloLibro(titulo, year, editores, editorial, issn, nombreLibro, volumen);
        for (int i = 0; i < autores.size(); i++) {
            capitulo.agregarAutor(autores.get(i));
        }
        investigador.agregarResultado(capitulo);
        this.guardar();
        return capitulo;
    }

    public Ponencia crearPonencia(Investigador investigador, String titulo, int year, String lugar,
                                  LocalDate fecha, String isbn) {
        validarInvestigador(investigador);
        Ponencia ponencia = new Ponencia(titulo, year, lugar, fecha, isbn);
        investigador.agregarResultado(ponencia);
        this.guardar();
        return ponencia;
    }

    private void validarInvestigador(Investigador investigador) {
        if (investigador == null) {
            throw new ValidacionException("El investigador es obligatorio.");
        }
    }

    public void eliminarResultado(Investigador investigador, ResultadoInvestigativo resultado) {
        if (investigador == null || resultado == null
                || !investigador.getResultados().contains(resultado)) {
            throw new EntidadNoEncontradaException("El resultado no pertenece al investigador.");
        }
        investigador.getResultados().remove(resultado);
        this.guardar();
    }

    public ArrayList<ResultadoInvestigativo> listarResultados() {
        return getResultados();
    }

    public ArrayList<ResultadoInvestigativo> listarPorInvestigador(Investigador investigador) {
        ArrayList<ResultadoInvestigativo> lista = new ArrayList<ResultadoInvestigativo>();
        if (investigador != null) {
            lista = investigador.getResultados();
        }
        return lista;
    }

    // =========================================================================
    // REPORTES
    // =========================================================================

    public ArrayList<Integer> obtenerYearsExistentes() {
        ArrayList<Integer> years = new ArrayList<Integer>();
        ArrayList<Investigador> investigadores = listarInvestigadores();
        for (int i = 0; i < investigadores.size(); i++) {
            ArrayList<ResultadoInvestigativo> resultados = investigadores.get(i).getResultados();
            for (int j = 0; j < resultados.size(); j++) {
                agregarYearOrdenado(years, resultados.get(j).getYear());
            }
        }
        ArrayList<CursoPosgrado> cursos = getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            ArrayList<MatriculaCurso> matriculas = cursos.get(i).getMatriculas();
            for (int j = 0; j < matriculas.size(); j++) {
                agregarYearOrdenado(years, matriculas.get(j).getYear());
            }
        }
        return years;
    }

    private void agregarYearOrdenado(ArrayList<Integer> years, int year) {
        if (!years.contains(year)) {
            int pos = 0;
            while (pos < years.size() && years.get(pos) < year) {
                pos = pos + 1;
            }
            years.add(pos, year);
        }
    }

    public ArrayList<String[]> reporteActividadPorDepartamento(int year) {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        ArrayList<Departamento> departamentos = getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            Departamento d = departamentos.get(i);
            int puntaje = d.calcularPuntajeInvestigativo(year);
            int cursos = contarCursosImpartidos(d, year);
            int creditos = d.calcularCreditos(year);
            if (puntaje > 0 || cursos > 0 || creditos > 0) {
                filas.add(new String[] {
                    d.getNombre(),
                    String.valueOf(puntaje),
                    String.valueOf(cursos),
                    String.valueOf(creditos)
                });
            }
        }
        return filas;
    }

    private int contarCursosImpartidos(Departamento departamento, int year) {
        int cursos = 0;
        Facultad f = getFacultad();
        if (f != null && f.getPlan() != null && f.getDepartamentos().contains(departamento)) {
            cursos = f.contarCursosImpartidos(departamento, year);
        }
        return cursos;
    }

    public ArrayList<String[]> reporteRankingInvestigadores(int year) {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        ArrayList<Investigador> investigadores = listarInvestigadores();
        ordenarPorPuntaje(investigadores, year);
        for (int i = 0; i < investigadores.size(); i++) {
            Investigador inv = investigadores.get(i);
            int total = inv.calcularPuntaje(year);
            if (total > 0) {
                int articulos = 0;
                int capitulos = 0;
                int ponencias = 0;
                for (int j = 0; j < inv.getResultados().size(); j++) {
                    ResultadoInvestigativo r = inv.getResultados().get(j);
                    if (r.getYear() == year) {
                        if (r instanceof Articulo) {
                            articulos = articulos + r.calcularPuntaje();
                        } else if (r instanceof CapituloLibro) {
                            capitulos = capitulos + r.calcularPuntaje();
                        } else if (r instanceof Ponencia) {
                            ponencias = ponencias + r.calcularPuntaje();
                        }
                    }
                }
                String tipo = "Estudiante";
                if (inv instanceof Docente) {
                    tipo = "Docente";
                }
                filas.add(new String[] {
                    String.valueOf(filas.size() + 1),
                    inv.getNombre(),
                    tipo,
                    String.valueOf(articulos),
                    String.valueOf(capitulos),
                    String.valueOf(ponencias),
                    String.valueOf(total)
                });
            }
        }
        return filas;
    }

    private void ordenarPorPuntaje(ArrayList<Investigador> lista, int year) {
        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = 0; j < lista.size() - 1 - i; j++) {
                if (lista.get(j).calcularPuntaje(year) < lista.get(j + 1).calcularPuntaje(year)) {
                    Investigador aux = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, aux);
                }
            }
        }
    }

    public ArrayList<String[]> reporteAvanceMaestria() {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        PlanEstudiosMaestria plan = getPlan();
        if (plan != null) {
            int totalPlan = plan.calcularTotalCreditos();
            for (int i = 0; i < plan.getMatriculas().size(); i++) {
                MatriculaMaestria m = plan.getMatriculas().get(i);
                String visto = "No";
                if (m.recibeVistoBueno()) {
                    visto = "S\u00CD";
                }
                filas.add(new String[] {
                    m.getDocente().getNombre(),
                    String.valueOf(m.calcularCreditosAcumulados()),
                    String.valueOf(totalPlan),
                    describirPendientes(m.cursosPendientes()),
                    visto
                });
            }
        }
        return filas;
    }

    private String describirPendientes(ArrayList<CursoPosgrado> pendientes) {
        String texto = "Ninguno";
        if (!pendientes.isEmpty()) {
            texto = "";
            for (int i = 0; i < pendientes.size(); i++) {
                if (i > 0) {
                    texto = texto + ", ";
                }
                texto = texto + pendientes.get(i).getTema();
            }
        }
        return texto;
    }

    public ArrayList<String[]> reporteRendimientoPorCurso(int year) {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        ArrayList<CursoPosgrado> cursos = getCursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoPosgrado curso = cursos.get(i);
            if (curso.fueImpartido(year)) {
                int matriculados = curso.contarMatriculados(year);
                int aprobados = curso.contarAprobados(year);
                int sinNota = contarSinNota(curso, year);
                String profesor = "N/A";
                if (curso.getProfesor() != null) {
                    profesor = curso.getProfesor().getNombre();
                }
                String promedio = "-";
                if (matriculados - sinNota > 0) {
                    promedio = String.format("%.2f", curso.calcularNotaPromedio(year));
                }
                filas.add(new String[] {
                    curso.getTema(),
                    profesor,
                    String.valueOf(matriculados),
                    String.valueOf(aprobados),
                    String.valueOf(matriculados - sinNota - aprobados),
                    String.valueOf(sinNota),
                    promedio
                });
            }
        }
        return filas;
    }

    private int contarSinNota(CursoPosgrado curso, int year) {
        int total = 0;
        for (int i = 0; i < curso.getMatriculas().size(); i++) {
            MatriculaCurso m = curso.getMatriculas().get(i);
            if (m.getYear() == year && !m.estaEvaluada()) {
                total = total + 1;
            }
        }
        return total;
    }

    // =========================================================================
    // DATOS INICIALES DE PRUEBA
    // =========================================================================

    public void cargarDatosDePrueba() {
        this.setGuardadoAutomatico(false);
        try {
            crearDatosDePrueba();
        } finally {
            this.setGuardadoAutomatico(true);
        }
        this.guardar();
    }

    private void crearDatosDePrueba() {
        if (hayDatos()) {
            limpiar();
        }

        crearFacultad("Facultad de Ingenier\u00EDa Inform\u00E1tica");

        Departamento depProg = crearDepartamento("Programaci\u00F3n");
        Departamento depMate = crearDepartamento("Matem\u00E1tica");
        Departamento depRedes = crearDepartamento("Redes y Telem\u00E1tica");

        Docente d1 = crearDocente("Alejandra L\u00F3pez", "12345678901",
                CategoriaDocente.PROFESOR_TITULAR.name(), CategoriaCientifica.DOCTOR.name(), depProg);
        Docente d3 = crearDocente("Pedro \u00C1lvarez", "34567890123",
                CategoriaDocente.PROFESOR_TITULAR.name(), CategoriaCientifica.DOCTOR.name(), depMate);
        Docente d4 = crearDocente("Carmen Ruiz", "56789012345",
                CategoriaDocente.PROFESOR_AUXILIAR.name(), CategoriaCientifica.DOCTOR.name(), depRedes);

        Docente d2 = crearDocente("Miguel P\u00E9rez", "23456789012",
                CategoriaDocente.PROFESOR_AUXILIAR.name(), CategoriaCientifica.MASTER.name(), depProg);
        Docente d5 = crearDocente("Luis Castro", "67890123456",
                CategoriaDocente.ASISTENTE.name(), CategoriaCientifica.MASTER.name(), depRedes);

        Docente d6 = crearDocente("Ana D\u00EDaz", "78901234567",
                CategoriaDocente.INSTRUCTOR.name(), CategoriaCientifica.NINGUNA.name(), depMate);

        Estudiante e1 = crearEstudiante("Luisa G\u00F3mez", "45678901234");
        Estudiante e2 = crearEstudiante("Javier Torres", "89012345678");

        LineaInvestigacion lineaIA = crearLinea("Inteligencia Artificial", d1);
        LineaInvestigacion lineaRedes = crearLinea("Seguridad en Redes", d4);

        agregarParticipacion(d1, lineaIA, "Redes neuronales");
        agregarParticipacion(d2, lineaIA, "Procesamiento de lenguaje natural");
        agregarParticipacion(e1, lineaIA, "Visi\u00F3n por computadora");
        agregarParticipacion(d4, lineaRedes, "Criptograf\u00EDa");
        agregarParticipacion(d5, lineaRedes, "Protocolos seguros");
        agregarParticipacion(e2, lineaRedes, "Firewalls");

        crearArticulo(d1, "Redes Neuronales en 2025", 2025, 1, 1, "10-20", GrupoImpacto.WOS);
        crearArticulo(d2, "Algoritmos Gen\u00E9ticos 2025", 2025, 2, 2, "21-30", GrupoImpacto.GRUPO_1);
        crearCapitulo(d4, "Seguridad B\u00E1sica", 2025,
                autores("Carmen Ruiz", "Luis Castro"), "Editores", "Prentice", "ISSN-999", "Redes", 1);

        crearArticulo(d1, "Deep Learning aplicado", 2026, 3, 12, "1-15", GrupoImpacto.WOS);
        crearArticulo(d3, "Modelos Matem\u00E1ticos", 2026, 4, 5, "16-30", GrupoImpacto.GRUPO_2);
        crearArticulo(d5, "Firewalls Modernos", 2026, 5, 8, "31-45", GrupoImpacto.GRUPO_3);
        crearCapitulo(d3, "Introducci\u00F3n a la IA", 2026,
                autores("Pedro \u00C1lvarez"), "Editor", "Prentice", "ISSN-123", "IA Moderna", 1);
        crearCapitulo(d6, "L\u00F3gica Matem\u00E1tica", 2026,
                autores("Ana D\u00EDaz", "Pedro \u00C1lvarez"), "Editor", "McGraw", "ISSN-456", "L\u00F3gica", 2);
        crearPonencia(e1, "Reconocimiento de patrones", 2026, "La Habana", LocalDate.of(2026, 5, 10), "ISBN-456");
        crearPonencia(e2, "Seguridad en IoT", 2026, "Varadero", LocalDate.of(2026, 6, 15), "ISBN-789");

        PlanEstudiosMaestria plan = crearPlan("Maestr\u00EDa en Inform\u00E1tica");

        CursoPosgrado c1 = crearCurso("Machine Learning", "Aprender modelos", 4, d1);
        CursoPosgrado c2 = crearCurso("Estad\u00EDstica Avanzada", "Fundamentos", 3, d3);
        CursoPosgrado c3 = crearCurso("Ciberseguridad", "Proteger redes", 4, d4);

        matricularDocenteEnCurso(d2, c1, 2026, 5);
        matricularDocenteEnCurso(d2, c2, 2026, 4);
        matricularDocenteEnCurso(d2, c3, 2026, 3);
        matricularDocenteEnCurso(d5, c1, 2026, 4);
        matricularDocenteEnCurso(d5, c2, 2026, 2);
        matricularDocenteEnCurso(d5, c3, 2025, 5);
        matricularDocenteEnCurso(d6, c1, 2025, 3);
        matricularDocenteEnCurso(d6, c2, 2025, 5);
        matricularDocenteEnCurso(d6, c3, 2026);
        matricularDocenteEnCurso(d3, c1, 2026, 5);

        matricularDocenteEnPlan(d2, plan);
        matricularDocenteEnPlan(d5, plan);
        matricularDocenteEnPlan(d6, plan);
    }

    private ArrayList<String> autores(String... nombres) {
        ArrayList<String> lista = new ArrayList<String>();
        for (int i = 0; i < nombres.length; i++) {
            lista.add(nombres[i]);
        }
        return lista;
    }

    // =========================================================================
    // DATOS FORMATEADOS PARA LISTADOS (la interfaz no necesita conocer el dominio)
    // =========================================================================

    public String[] columnasListado(String entidad) {
        String[] cols;
        if ("Investigadores".equals(entidad)) {
            cols = new String[] {"Tipo", "Nombre", "CI", "Categor\u00EDa docente", "Categor\u00EDa cient\u00EDfica", "Puntaje total"};
        } else if ("Resultados investigativos".equals(entidad)) {
            cols = new String[] {"Investigador", "Tipo", "T\u00EDtulo", "A\u00F1o", "Puntaje"};
        } else if ("Departamentos".equals(entidad)) {
            cols = new String[] {"Departamento", "Cantidad de docentes"};
        } else if ("L\u00EDneas de investigaci\u00F3n".equals(entidad)) {
            cols = new String[] {"L\u00EDnea", "Responsable", "Integrantes"};
        } else if ("Cursos de posgrado".equals(entidad)) {
            cols = new String[] {"Tema", "Objetivos", "Cr\u00E9ditos", "Profesor", "Matr\u00EDculas"};
        } else if ("Matr\u00EDculas de cursos".equals(entidad)) {
            cols = new String[] {"Docente", "Curso", "A\u00F1o", "Nota", "Estado"};
        } else {
            cols = new String[] {"Docente", "Cr\u00E9ditos acumulados", "Visto bueno"};
        }
        return cols;
    }

    public ArrayList<String[]> filasListado(String entidad) {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        if ("Investigadores".equals(entidad)) {
            ArrayList<Investigador> lista = listarInvestigadores();
            for (int i = 0; i < lista.size(); i++) {
                Investigador inv = lista.get(i);
                String tipo = "Estudiante";
                String catDocente = "-";
                String catCientifica = "-";
                if (inv instanceof Docente) {
                    Docente d = (Docente) inv;
                    tipo = "Docente";
                    catDocente = d.getCategoriaDocente().name();
                    catCientifica = d.getCategoriaCientifica().name();
                }
                filas.add(new String[] {tipo, inv.getNombre(), inv.getCi(), catDocente, catCientifica,
                    String.valueOf(inv.calcularPuntaje())});
            }
        } else if ("Resultados investigativos".equals(entidad)) {
            ArrayList<Investigador> lista = listarInvestigadores();
            for (int i = 0; i < lista.size(); i++) {
                Investigador inv = lista.get(i);
                for (int j = 0; j < inv.getResultados().size(); j++) {
                    ResultadoInvestigativo r = inv.getResultados().get(j);
                    filas.add(new String[] {inv.getNombre(), r.obtenerTipo(), r.getTitulo(),
                        String.valueOf(r.getYear()), String.valueOf(r.calcularPuntaje())});
                }
            }
        } else if ("Departamentos".equals(entidad)) {
            ArrayList<Departamento> lista = listarDepartamentos();
            for (int i = 0; i < lista.size(); i++) {
                Departamento d = lista.get(i);
                filas.add(new String[] {d.getNombre(), String.valueOf(d.getDocentes().size())});
            }
        } else if ("L\u00EDneas de investigaci\u00F3n".equals(entidad)) {
            ArrayList<LineaInvestigacion> lista = listarLineas();
            for (int i = 0; i < lista.size(); i++) {
                LineaInvestigacion l = lista.get(i);
                filas.add(new String[] {l.getNombre(), l.getResponsable().getNombre(),
                    String.valueOf(l.getParticipaciones().size())});
            }
        } else if ("Cursos de posgrado".equals(entidad)) {
            ArrayList<CursoPosgrado> lista = listarCursos();
            for (int i = 0; i < lista.size(); i++) {
                CursoPosgrado c = lista.get(i);
                String profesor = "N/A";
                if (c.getProfesor() != null) {
                    profesor = c.getProfesor().getNombre();
                }
                filas.add(new String[] {c.getTema(), c.getObjetivos(), String.valueOf(c.getCreditos()),
                    profesor, String.valueOf(c.getMatriculas().size())});
            }
        } else if ("Matr\u00EDculas de cursos".equals(entidad)) {
            ArrayList<CursoPosgrado> lista = listarCursos();
            for (int i = 0; i < lista.size(); i++) {
                CursoPosgrado c = lista.get(i);
                for (int j = 0; j < c.getMatriculas().size(); j++) {
                    MatriculaCurso m = c.getMatriculas().get(j);
                    String estado = "Sin nota";
                    String nota = "-";
                    if (m.estaEvaluada()) {
                        nota = String.valueOf(m.getNota());
                        estado = "Suspenso";
                        if (m.estaAprobado()) {
                            estado = "Aprobado";
                        }
                    }
                    filas.add(new String[] {m.getDocente().getNombre(), c.getTema(),
                        String.valueOf(m.getYear()), nota, estado});
                }
            }
        } else {
            ArrayList<MatriculaMaestria> lista = listarMatriculasMaestria();
            for (int i = 0; i < lista.size(); i++) {
                MatriculaMaestria m = lista.get(i);
                String visto = "No";
                if (m.recibeVistoBueno()) {
                    visto = "S\u00CD";
                }
                filas.add(new String[] {m.getDocente().getNombre(),
                    String.valueOf(m.calcularCreditosAcumulados()), visto});
            }
        }
        return filas;
    }

    public boolean listadoModificable(String entidad) {
        return "Investigadores".equals(entidad)
                || "Cursos de posgrado".equals(entidad)
                || "Matr\u00EDculas de cursos".equals(entidad);
    }

    // Operaciones de modificaci\u00F3n/eliminaci\u00F3n desde PanelListados, sin exponer el dominio
    public void modificarDocentePorCi(String ci, String nombre, String nuevaCi,
                                      String categoriaDocente, String categoriaCientifica) {
        Docente d = buscarDocentePorCi(ci);
        modificarDocente(d, nombre, nuevaCi, categoriaDocente, categoriaCientifica);
    }

    public void modificarEstudiantePorCi(String ci, String nombre, String nuevaCi) {
        Estudiante e = buscarEstudiantePorCi(ci);
        modificarEstudiante(e, nombre, nuevaCi);
    }

    public void modificarCursoPorTema(String tema, String nuevoTema, String objetivos, int creditos) {
        ArrayList<CursoPosgrado> lista = listarCursos();
        CursoPosgrado c = null;
        for (int i = 0; i < lista.size() && c == null; i++) {
            if (lista.get(i).getTema().equals(tema)) {
                c = lista.get(i);
            }
        }
        if (c != null) {
            modificarCurso(c, nuevoTema, objetivos, creditos, c.getProfesor());
        }
    }

    public void eliminarDocentePorCi(String ci) {
        Docente d = buscarDocentePorCi(ci);
        if (d != null) {
            eliminarDocente(d);
        }
    }

    public void eliminarEstudiantePorCi(String ci) {
        Estudiante e = buscarEstudiantePorCi(ci);
        if (e != null) {
            eliminarEstudiante(e);
        }
    }

    public void eliminarDepartamentoPorNombre(String nombre) {
        ArrayList<Departamento> lista = listarDepartamentos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getNombre().equals(nombre)) {
                eliminarDepartamento(lista.get(i));
            }
        }
    }

    public void eliminarLineaPorNombre(String nombre) {
        ArrayList<LineaInvestigacion> lista = listarLineas();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getNombre().equals(nombre)) {
                eliminarLinea(lista.get(i));
            }
        }
    }

    public void eliminarCursoPorTema(String tema) {
        ArrayList<CursoPosgrado> lista = listarCursos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getTema().equals(tema)) {
                eliminarCurso(lista.get(i));
            }
        }
    }

    public void eliminarResultadoDeInvestigador(String ci, String titulo, int year) {
        Investigador inv = buscarDocentePorCi(ci);
        if (inv == null) {
            inv = buscarEstudiantePorCi(ci);
        }
        if (inv != null) {
            ArrayList<ResultadoInvestigativo> res = inv.getResultados();
            for (int i = 0; i < res.size(); i++) {
                if (res.get(i).getTitulo().equals(titulo) && res.get(i).getYear() == year) {
                    eliminarResultado(inv, res.get(i));
                    i = res.size();
                }
            }
        }
    }

    public void eliminarMatriculaCursoPorDatos(String ciDocente, String temaCurso, int year) {
        ArrayList<CursoPosgrado> cursos = listarCursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoPosgrado c = cursos.get(i);
            if (c.getTema().equals(temaCurso)) {
                ArrayList<MatriculaCurso> ms = c.getMatriculas();
                for (int j = 0; j < ms.size(); j++) {
                    MatriculaCurso m = ms.get(j);
                    if (m.getDocente().getCi().equals(ciDocente) && m.getYear() == year) {
                        eliminarMatricula(m);
                        j = ms.size();
                    }
                }
            }
        }
    }

    public void eliminarMatriculaMaestriaPorCi(String ci) {
        Docente d = buscarDocentePorCi(ci);
        if (d != null) {
            MatriculaMaestria m = buscarMatriculaMaestria(d);
            if (m != null) {
                eliminarMatriculaMaestria(m);
            }
        }
    }

    public void modificarNotaMatricula(String nombreDocente, String temaCurso, int year, int nota) {
        ArrayList<CursoPosgrado> cursos = listarCursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoPosgrado c = cursos.get(i);
            if (c.getTema().equals(temaCurso)) {
                ArrayList<MatriculaCurso> ms = c.getMatriculas();
                for (int j = 0; j < ms.size(); j++) {
                    MatriculaCurso m = ms.get(j);
                    if (m.getDocente().getNombre().equals(nombreDocente) && m.getYear() == year) {
                        emitirNota(c.getProfesor(), m, nota);
                        j = ms.size();
                    }
                }
            }
        }
    }
}