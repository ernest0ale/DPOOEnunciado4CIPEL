package interfaz;

import java.util.ArrayList;
import controladores.ServicioReportes;

// Reporte 2: ranking de investigadores por puntaje en un año.
// Responsable: Armando Villavicencio Meneses.
//El método se encuentra en el paquete de controladores con el nombre reporteRankingInvestigadores(year).
public class ReporteRankingInvestigadores implements Reporte {

    private final ServicioReportes servicio;

    public ReporteRankingInvestigadores() {
        this.servicio = new ServicioReportes();
    }

    @Override
    public String getNombre() {
        return "Ranking de investigadores por puntaje";
    }

    @Override
    public String getTitulo(int year) {
        return "Ranking de investigadores por puntaje en " + year;
    }

    @Override
    public boolean requiereYear() {
        return true;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"Posici\u00F3n", "Investigador", "Tipo", "Art\u00EDculos", "Cap\u00EDtulos", "Ponencias", "Total"};
    }

    @Override
    public ArrayList<String[]> generar(int year) {
        return this.servicio.reporteRankingInvestigadores(year);
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
