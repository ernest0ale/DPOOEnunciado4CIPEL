package logica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y recupera toda la información de la facultad en un archivo de texto
 * UTF-8. Cada línea es un registro: el tipo y sus campos separados por "|".
 * Los objetos se relacionan por el CI del investigador o por la posición del
 * departamento, la línea o el curso en el archivo. Solo depende del modelo.
 */
public class PersistenciaTxt {

    private static final String CABECERA = "CIPEL|1";
    private static final char SEPARADOR = '|';

    private final Path ruta;

    public PersistenciaTxt(Path ruta) {
        this.ruta = ruta;
    }

    public Path getRuta() {
        return ruta;
    }

    public boolean existe() {
        return Files.exists(ruta);
    }

    // ------------------------------------------------------------ guardar

    public void guardar(Facultad facultad) {
        List<String> lineas = new ArrayList<String>();
        lineas.add(CABECERA);
        lineas.add(registro("FACULTAD", facultad.getNombre()));
        if (facultad.getPlan() != null) {
            lineas.add(registro("PLAN", facultad.getPlan().getNombre()));
        }
        ArrayList<Departamento> departamentos = facultad.getDepartamentos();
        for (int i = 0; i < departamentos.size(); i++) {
            lineas.add(registro("DEPARTAMENTO", departamentos.get(i).getNombre()));
        }
        for (int i = 0; i < departamentos.size(); i++) {
            ArrayList<Docente> docentes = departamentos.get(i).getDocentes();
            for (int j = 0; j < docentes.size(); j++) {
                Docente d = docentes.get(j);
                lineas.add(registro("DOCENTE", d.getCi(), d.getNombre(), d.getCategoriaDocente().name(),
                        d.getCategoriaCientifica().name(), String.valueOf(i)));
            }
        }
        ArrayList<Estudiante> estudiantes = facultad.getEstudiantes();
        for (int i = 0; i < estudiantes.size(); i++) {
            lineas.add(registro("ESTUDIANTE", estudiantes.get(i).getCi(), estudiantes.get(i).getNombre()));
        }
        ArrayList<LineaInvestigacion> lineasInv = facultad.getLineas();
        for (int i = 0; i < lineasInv.size(); i++) {
            lineas.add(registro("LINEA", lineasInv.get(i).getNombre(), lineasInv.get(i).getResponsable().getCi()));
        }
        for (int i = 0; i < lineasInv.size(); i++) {
            ArrayList<ParticipacionLinea> participaciones = lineasInv.get(i).getParticipaciones();
            for (int j = 0; j < participaciones.size(); j++) {
                lineas.add(registro("PARTICIPACION", String.valueOf(i),
                        participaciones.get(j).getInvestigador().getCi(), participaciones.get(j).getTema()));
            }
        }
        guardarPlan(facultad, lineas);
        ArrayList<Investigador> investigadores = facultad.obtenerInvestigadores();
        for (int i = 0; i < investigadores.size(); i++) {
            guardarResultados(investigadores.get(i), lineas);
        }
        escribir(lineas);
    }

    private void guardarPlan(Facultad facultad, List<String> lineas) {
        PlanEstudiosMaestria plan = facultad.getPlan();
        if (plan != null) {
            ArrayList<CursoPosgrado> cursos = plan.getCursos();
            for (int i = 0; i < cursos.size(); i++) {
                CursoPosgrado c = cursos.get(i);
                lineas.add(registro("CURSO", c.getTema(), c.getObjetivos(), String.valueOf(c.getCreditos()),
                        c.getProfesor().getCi()));
            }
            for (int i = 0; i < cursos.size(); i++) {
                ArrayList<MatriculaCurso> matriculas = cursos.get(i).getMatriculas();
                for (int j = 0; j < matriculas.size(); j++) {
                    MatriculaCurso m = matriculas.get(j);
                    String nota = "";
                    if (m.estaEvaluada()) {
                        nota = String.valueOf(m.getNota());
                    }
                    lineas.add(registro("MATRICULA_CURSO", String.valueOf(i), m.getDocente().getCi(),
                            String.valueOf(m.getYear()), nota));
                }
            }
            ArrayList<MatriculaMaestria> maestria = plan.getMatriculas();
            for (int i = 0; i < maestria.size(); i++) {
                lineas.add(registro("MATRICULA_MAESTRIA", maestria.get(i).getDocente().getCi()));
            }
        }
    }

    private void guardarResultados(Investigador investigador, List<String> lineas) {
        ArrayList<ResultadoInvestigativo> resultados = investigador.getResultados();
        for (int i = 0; i < resultados.size(); i++) {
            ResultadoInvestigativo r = resultados.get(i);
            String ci = investigador.getCi();
            String year = String.valueOf(r.getYear());
            if (r instanceof Articulo) {
                Articulo a = (Articulo) r;
                lineas.add(registro("ARTICULO", ci, a.getTitulo(), year, String.valueOf(a.getNumero()),
                        String.valueOf(a.getVolumen()), a.getPaginas(), a.getGrupoImpacto().name()));
            } else if (r instanceof CapituloLibro) {
                CapituloLibro c = (CapituloLibro) r;
                List<String> campos = new ArrayList<String>();
                campos.add(ci);
                campos.add(c.getTitulo());
                campos.add(year);
                campos.add(c.getEditores());
                campos.add(c.getEditorial());
                campos.add(c.getIssn());
                campos.add(c.getNombreLibro());
                campos.add(String.valueOf(c.getVolumen()));
                campos.addAll(c.getAutores());
                lineas.add(registro("CAPITULO", campos.toArray(new String[0])));
            } else {
                Ponencia p = (Ponencia) r;
                lineas.add(registro("PONENCIA", ci, p.getTitulo(), year, p.getLugar(), p.getFecha().toString(),
                        p.getIsbn()));
            }
        }
    }

    private void escribir(List<String> lineas) {
        try {
            Path carpeta = ruta.toAbsolutePath().getParent();
            Files.createDirectories(carpeta);
            Path temporal = carpeta.resolve(ruta.getFileName().toString() + ".tmp");
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            Files.move(temporal, ruta.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudieron guardar los datos en " + ruta + ": " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------- cargar

    /** Devuelve la facultad guardada, o null si todavía no existe el archivo. */
    public Facultad cargar() {
        Facultad facultad = null;
        if (existe()) {
            List<String> lineas = leer();
            Contexto ctx = new Contexto();
            validarCabecera(lineas);
            for (int i = 1; i < lineas.size(); i++) {
                if (!lineas.get(i).trim().isEmpty()) {
                    procesarLinea(ctx, lineas.get(i), i + 1);
                }
            }
            if (ctx.facultad == null) {
                throw new PersistenciaException("El archivo de datos no contiene la facultad.");
            }
            facultad = ctx.facultad;
        }
        return facultad;
    }

    public void respaldarArchivoDanado() {
        try {
            if (existe()) {
                Path copia = ruta.toAbsolutePath().resolveSibling(ruta.getFileName().toString() + ".danado");
                Files.copy(ruta, copia, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la copia del archivo da\u00F1ado.", e);
        }
    }

    private List<String> leer() {
        List<String> lineas = null;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo de datos " + ruta + ": " + e.getMessage(), e);
        }
        return lineas;
    }

    private void validarCabecera(List<String> lineas) {
        if (lineas.isEmpty() || !CABECERA.equals(lineas.get(0).trim())) {
            throw new PersistenciaException("El archivo de datos no tiene el formato esperado.");
        }
    }

    private void procesarLinea(Contexto ctx, String linea, int numero) {
        try {
            String[] p = separar(linea);
            String tipo = p[0];
            if ("FACULTAD".equals(tipo)) {
                ctx.facultad = new Facultad(p[1]);
            } else if ("PLAN".equals(tipo)) {
                ctx.facultad.setPlan(new PlanEstudiosMaestria(p[1]));
            } else if ("DEPARTAMENTO".equals(tipo)) {
                Departamento d = new Departamento(p[1]);
                ctx.facultad.agregarDepartamento(d);
                ctx.departamentos.add(d);
            } else if ("DOCENTE".equals(tipo)) {
                Docente d = new Docente(p[2], p[1], CategoriaDocente.valueOf(p[3]), CategoriaCientifica.valueOf(p[4]));
                ctx.departamentos.get(Integer.parseInt(p[5])).agregarDocente(d);
                ctx.investigadores.put(d.getCi(), d);
            } else if ("ESTUDIANTE".equals(tipo)) {
                Estudiante e = new Estudiante(p[2], p[1]);
                ctx.facultad.agregarEstudiante(e);
                ctx.investigadores.put(e.getCi(), e);
            } else if ("LINEA".equals(tipo)) {
                LineaInvestigacion l = new LineaInvestigacion(p[1], (Docente) ctx.investigador(p[2]));
                ctx.facultad.agregarLinea(l);
                ctx.lineas.add(l);
            } else if ("PARTICIPACION".equals(tipo)) {
                LineaInvestigacion l = ctx.lineas.get(Integer.parseInt(p[1]));
                l.agregarParticipacion(new ParticipacionLinea(ctx.investigador(p[2]), l, p[3]));
            } else {
                procesarPlanYResultados(ctx, tipo, p);
            }
        } catch (PersistenciaException e) {
            throw new PersistenciaException("L\u00EDnea " + numero + " del archivo de datos: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("L\u00EDnea " + numero + " del archivo de datos no v\u00E1lida: "
                    + e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new PersistenciaException("L\u00EDnea " + numero
                    + " del archivo de datos da\u00F1ada (formato o valor no v\u00E1lido).", e);
        }
    }

    private void procesarPlanYResultados(Contexto ctx, String tipo, String[] p) {
        if ("CURSO".equals(tipo)) {
            CursoPosgrado c = new CursoPosgrado(p[1], p[2], Integer.parseInt(p[3]), (Docente) ctx.investigador(p[4]));
            ctx.facultad.getPlan().agregarCurso(c);
            ctx.cursos.add(c);
        } else if ("MATRICULA_CURSO".equals(tipo)) {
            CursoPosgrado c = ctx.cursos.get(Integer.parseInt(p[1]));
            Docente d = (Docente) ctx.investigador(p[2]);
            int year = Integer.parseInt(p[3]);
            MatriculaCurso m = new MatriculaCurso(d, c, year);
            c.agregarMatricula(m);
            d.agregarMatricula(m);
            if (!p[4].isEmpty()) {
                c.getProfesor().emitirNota(m, Integer.parseInt(p[4]));
            }
        } else if ("MATRICULA_MAESTRIA".equals(tipo)) {
            ctx.facultad.getPlan().matricular((Docente) ctx.investigador(p[1]));
        } else if ("ARTICULO".equals(tipo)) {
            ctx.investigador(p[1]).agregarResultado(new Articulo(p[2], Integer.parseInt(p[3]),
                    Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6], GrupoImpacto.valueOf(p[7])));
        } else if ("CAPITULO".equals(tipo)) {
            CapituloLibro c = new CapituloLibro(p[2], Integer.parseInt(p[3]), p[4], p[5], p[6], p[7],
                    Integer.parseInt(p[8]));
            for (int i = 9; i < p.length; i++) {
                c.agregarAutor(p[i]);
            }
            ctx.investigador(p[1]).agregarResultado(c);
        } else if ("PONENCIA".equals(tipo)) {
            ctx.investigador(p[1]).agregarResultado(new Ponencia(p[2], Integer.parseInt(p[3]), p[4],
                    LocalDate.parse(p[5]), p[6]));
        } else {
            throw new PersistenciaException("tipo de registro desconocido (" + tipo + ")");
        }
    }

    /** Objetos ya creados mientras se lee el archivo, para resolver las referencias. */
    private static class Contexto {
        private Facultad facultad;
        private final List<Departamento> departamentos = new ArrayList<Departamento>();
        private final List<LineaInvestigacion> lineas = new ArrayList<LineaInvestigacion>();
        private final List<CursoPosgrado> cursos = new ArrayList<CursoPosgrado>();
        private final Map<String, Investigador> investigadores = new HashMap<String, Investigador>();

        private Investigador investigador(String ci) {
            Investigador encontrado = investigadores.get(ci);
            if (encontrado == null) {
                throw new PersistenciaException("no existe el investigador con CI " + ci);
            }
            return encontrado;
        }
    }

    // ----------------------------------------------- formato de los campos

    private static String registro(String tipo, String... campos) {
        StringBuilder sb = new StringBuilder(tipo);
        for (int i = 0; i < campos.length; i++) {
            sb.append(SEPARADOR).append(escapar(campos[i]));
        }
        return sb.toString();
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == SEPARADOR) {
                sb.append("\\p");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String[] separar(String linea) {
        List<String> campos = new ArrayList<String>();
        StringBuilder actual = new StringBuilder();
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == SEPARADOR) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else if (c == '\\' && i + 1 < linea.length()) {
                i++;
                actual.append(desescapar(linea.charAt(i)));
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos.toArray(new String[0]);
    }

    private static char desescapar(char c) {
        char resultado = c;
        if (c == 'p') {
            resultado = SEPARADOR;
        } else if (c == 'n') {
            resultado = '\n';
        } else if (c == 'r') {
            resultado = '\r';
        }
        return resultado;
    }
}
