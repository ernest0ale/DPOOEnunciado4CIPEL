package interfaz;

import java.util.ArrayList;

import controladores.SistemaCipel;

// Reporte 1: actividad investigativa y de posgrado por departamento en un año.
// Responsable: Armando Villavicencio Meneses.
// El método se encuentra en la clase controladora SistemaCipel con el nombre
// reporteActividadPorDepartamento(year).
public class ReporteActividadDepartamento implements Reporte {
	
	@Override
	public String getNombre() {
		return "Actividad por departamento en un a\u00F1o";
	}
	
	@Override
	public String getTitulo(int year) {
		return "Actividad investigativa y de posgrado por departamento en " + year;
	}
	
	@Override
	public boolean requiereYear() {
		return true;
	}
	
	@Override
	public String[] getColumnas() {
		return new String[] {"Departamento", "Puntaje investigativo", "Cursos impartidos", "Cr\u00E9ditos obtenidos"};
	}
	
	@Override
	public ArrayList<String[]> generar(int year) {
		return SistemaCipel.getInstancia().reporteActividadPorDepartamento(year);
	}
	
	@Override
	public String toString() {
		return getNombre();
	}
}