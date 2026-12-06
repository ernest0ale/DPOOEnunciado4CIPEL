package controladores;

import java.time.LocalDate;
import java.util.ArrayList;
import logica.CategoriaCientifica;
import logica.CategoriaDocente;
import logica.CursoPosgrado;
import logica.Departamento;
import logica.Docente;
import logica.Estudiante;
import logica.Facultad;
import logica.GrupoImpacto;
import logica.LineaInvestigacion;
import logica.PlanEstudiosMaestria;
import logica.SistemaCipel;

public class ServicioDatosIniciales {

    private final SistemaCipel sistema;
    private final ServicioEstructura servicioEstructura;
    private final ServicioInvestigador servicioInvestigador;
    private final ServicioCurso servicioCurso;
    private final ServicioResultado servicioResultado;

    public ServicioDatosIniciales() {
        this.sistema = SistemaCipel.getInstancia();
        this.servicioEstructura = new ServicioEstructura();
        this.servicioInvestigador = new ServicioInvestigador();
        this.servicioCurso = new ServicioCurso();
        this.servicioResultado = new ServicioResultado();
    }

    public void cargarDatosDePrueba() {
        sistema.setGuardadoAutomatico(false);
        try {
            crearDatosDePrueba();
        } finally {
            sistema.setGuardadoAutomatico(true);
        }
        sistema.guardar();
    }

    private void crearDatosDePrueba() {
        if (sistema.hayDatos()) {
            sistema.limpiar();
        }

        // 1. Crear Facultad
        Facultad facultad = servicioEstructura.crearFacultad("Facultad de Ingenier\u00EDa Inform\u00E1tica");

        // 2. Crear Departamentos
        Departamento depProg = servicioEstructura.crearDepartamento("Programaci\u00F3n");
        Departamento depMate = servicioEstructura.crearDepartamento("Matem\u00E1tica");
        Departamento depRedes = servicioEstructura.crearDepartamento("Redes y Telem\u00E1tica");

        // 3. Crear Docentes (Distintas categorías para probar restricciones)
        // Doctores (pueden impartir cursos)
        Docente d1 = servicioInvestigador.crearDocente("Alejandra L\u00F3pez", "12345678901",
                CategoriaDocente.PROFESOR_TITULAR.name(), CategoriaCientifica.DOCTOR.name(), depProg);
        Docente d3 = servicioInvestigador.crearDocente("Pedro \u00C1lvarez", "34567890123",
                CategoriaDocente.PROFESOR_TITULAR.name(), CategoriaCientifica.DOCTOR.name(), depMate);
        Docente d4 = servicioInvestigador.crearDocente("Carmen Ruiz", "56789012345",
                CategoriaDocente.PROFESOR_AUXILIAR.name(), CategoriaCientifica.DOCTOR.name(), depRedes);

        // Máster (puede recibir cursos, no impartir)
        Docente d2 = servicioInvestigador.crearDocente("Miguel P\u00E9rez", "23456789012",
                CategoriaDocente.PROFESOR_AUXILIAR.name(), CategoriaCientifica.MASTER.name(), depProg);
        Docente d5 = servicioInvestigador.crearDocente("Luis Castro", "67890123456",
                CategoriaDocente.ASISTENTE.name(), CategoriaCientifica.MASTER.name(), depRedes);

        // Sin categoría científica (solo para investigación)
        Docente d6 = servicioInvestigador.crearDocente("Ana D\u00EDaz", "78901234567",
                CategoriaDocente.INSTRUCTOR.name(), CategoriaCientifica.NINGUNA.name(), depMate);

        // 4. Crear Estudiantes
        Estudiante e1 = servicioInvestigador.crearEstudiante("Luisa G\u00F3mez", "45678901234");
        Estudiante e2 = servicioInvestigador.crearEstudiante("Javier Torres", "89012345678");

        // 5. Crear Líneas de Investigación (con sus responsables)
        LineaInvestigacion lineaIA = servicioEstructura.crearLinea("Inteligencia Artificial", d1);
        LineaInvestigacion lineaRedes = servicioEstructura.crearLinea("Seguridad en Redes", d4);

        // 6. Participaciones en Líneas
        servicioEstructura.agregarParticipacion(d1, lineaIA, "Redes neuronales");
        servicioEstructura.agregarParticipacion(d2, lineaIA, "Procesamiento de lenguaje natural");
        servicioEstructura.agregarParticipacion(e1, lineaIA, "Visi\u00F3n por computadora");
        servicioEstructura.agregarParticipacion(d4, lineaRedes, "Criptograf\u00EDa");
        servicioEstructura.agregarParticipacion(d5, lineaRedes, "Protocolos seguros");
        servicioEstructura.agregarParticipacion(e2, lineaRedes, "Firewalls");

        // 7. Crear Resultados Investigativos (Diferentes años y tipos)
        // Año 2025
        servicioResultado.crearArticulo(d1, "Redes Neuronales en 2025", 2025, 1, 1, "10-20", GrupoImpacto.WOS);
        servicioResultado.crearArticulo(d2, "Algoritmos Gen\u00E9ticos 2025", 2025, 2, 2, "21-30", GrupoImpacto.GRUPO_1);
        servicioResultado.crearCapitulo(d4, "Seguridad B\u00E1sica", 2025, autores("Carmen Ruiz", "Luis Castro"), "Editores", "Prentice", "ISSN-999", "Redes", 1);
        
        // Año 2026
        servicioResultado.crearArticulo(d1, "Deep Learning aplicado", 2026, 3, 12, "1-15", GrupoImpacto.WOS);
        servicioResultado.crearArticulo(d3, "Modelos Matem\u00E1ticos", 2026, 4, 5, "16-30", GrupoImpacto.GRUPO_2);
        servicioResultado.crearArticulo(d5, "Firewalls Modernos", 2026, 5, 8, "31-45", GrupoImpacto.GRUPO_3);
        servicioResultado.crearCapitulo(d3, "Introducci\u00F3n a la IA", 2026, autores("Pedro \u00C1lvarez"), "Editor", "Prentice", "ISSN-123", "IA Moderna", 1);
        servicioResultado.crearCapitulo(d6, "L\u00F3gica Matem\u00E1tica", 2026, autores("Ana D\u00EDaz", "Pedro \u00C1lvarez"), "Editor", "McGraw", "ISSN-456", "L\u00F3gica", 2);
        servicioResultado.crearPonencia(e1, "Reconocimiento de patrones", 2026, "La Habana", LocalDate.of(2026, 5, 10), "ISBN-456");
        servicioResultado.crearPonencia(e2, "Seguridad en IoT", 2026, "Varadero", LocalDate.of(2026, 6, 15), "ISBN-789");

        // 8. Crear Plan de Estudios y Cursos
        PlanEstudiosMaestria plan = servicioEstructura.crearPlan("Maestr\u00EDa en Inform\u00E1tica");
        
        CursoPosgrado c1 = servicioCurso.crearCurso("Machine Learning", "Aprender modelos", 4, d1);
        CursoPosgrado c2 = servicioCurso.crearCurso("Estad\u00EDstica Avanzada", "Fundamentos", 3, d3);
        CursoPosgrado c3 = servicioCurso.crearCurso("Ciberseguridad", "Proteger redes", 4, d4);

        // 9. Matrículas en cursos (con notas, en distintos años)
        servicioCurso.matricularDocenteEnCurso(d2, c1, 2026, 5);
        servicioCurso.matricularDocenteEnCurso(d2, c2, 2026, 4);
        servicioCurso.matricularDocenteEnCurso(d2, c3, 2026, 3);
        servicioCurso.matricularDocenteEnCurso(d5, c1, 2026, 4);
        servicioCurso.matricularDocenteEnCurso(d5, c2, 2026, 2);
        servicioCurso.matricularDocenteEnCurso(d5, c3, 2025, 5);
        servicioCurso.matricularDocenteEnCurso(d6, c1, 2025, 3);
        servicioCurso.matricularDocenteEnCurso(d6, c2, 2025, 5);
        servicioCurso.matricularDocenteEnCurso(d6, c3, 2026);
        servicioCurso.matricularDocenteEnCurso(d3, c1, 2026, 5);

        // 10. Matrículas en la maestría
        servicioEstructura.matricularDocenteEnPlan(d2, plan);
        servicioEstructura.matricularDocenteEnPlan(d5, plan);
        servicioEstructura.matricularDocenteEnPlan(d6, plan);
    }

    private ArrayList<String> autores(String... nombres) {
        ArrayList<String> lista = new ArrayList<String>();
        for (int i = 0; i < nombres.length; i++) {
            lista.add(nombres[i]);
        }
        return lista;
    }
}
