package logica;


public enum CategoriaCientifica {

    NINGUNA("Ninguna"),
    MASTER("M\u00E1ster"),
    DOCTOR("Doctor");

    private final String nombre;

    private CategoriaCientifica(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}