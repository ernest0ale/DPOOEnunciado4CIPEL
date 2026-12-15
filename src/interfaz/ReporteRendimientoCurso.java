package interfaz;

import java.util.ArrayList;
import controladores.ServicioReportes;

// Reporte 4: rendimiento de cada curso de posgrado en un año.
// Responsable: Ernesto Alejandro García Seuret.
// El método se encuentra en el paquete de controladores con el nombre reporteRendimientoPorCurso(year).
public class ReporteRendimientoCurso implements Reporte {

    private final ServicioReportes servicio;

    public ReporteRendimientoCurso() {
        this.servicio = new ServicioReportes();
    }

    @Override
    public String getNombre() {
        return "Rendimiento por curso de posgrado y a\u00F1o";
    }

    @Override
    public String getTitulo(int year) {
        return "Rendimiento de los cursos de posgrado impartidos en " + year;
    }

    @Override
    public boolean requiereYear() {
        return true;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"Curso", "Profesor", "Matriculados", "Aprobados", "Suspensos", "Sin nota", "Nota promedio"};
    }

    @Override
    public ArrayList<String[]> generar(int year) {
        return this.servicio.reporteRendimientoPorCurso(year);
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
