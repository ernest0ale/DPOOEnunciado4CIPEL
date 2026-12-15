package interfaz;

import java.util.ArrayList;
import controladores.ServicioReportes;

// Reporte 3: avance de los docentes matriculados hacia el visto bueno.
// Responsable: Ernesto Alejandro García Seuret.
//El método se encuentra en el paquete de controladores con el nombre reporteAvanceMaestria().
public class ReporteAvanceMaestria implements Reporte {

    private final ServicioReportes servicio;

    public ReporteAvanceMaestria() {
        this.servicio = new ServicioReportes();
    }

    @Override
    public String getNombre() {
        return "Avance hacia el visto bueno de la maestr\u00EDa";
    }

    @Override
    public String getTitulo(int year) {
        return "Avance de los docentes matriculados hacia el visto bueno de la maestr\u00EDa";
    }

    @Override
    public boolean requiereYear() {
        return false;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"Docente", "Cr\u00E9ditos acumulados", "Cr\u00E9ditos del plan", "Cursos pendientes", "Visto bueno"};
    }

    @Override
    public ArrayList<String[]> generar(int year) {
        return this.servicio.reporteAvanceMaestria();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
