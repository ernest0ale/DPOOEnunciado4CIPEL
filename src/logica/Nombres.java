package logica;

/**
 * Regla común a todos los nombres del sistema (facultad, departamento, plan,
 * línea, investigador, curso y autor): no pueden estar vacíos ni contener números.
 */
public final class Nombres {

    private Nombres() {
    }

    /** Devuelve el nombre sin espacios sobrantes o lanza ValidacionException si no cumple la regla. */
    public static String validar(String valor, String descripcion) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El " + descripcion + " no puede estar vacío.");
        }
        String limpio = valor.trim();
        for (int i = 0; i < limpio.length(); i++) {
            if (Character.isDigit(limpio.charAt(i))) {
                throw new ValidacionException("El " + descripcion + " no puede contener números.");
            }
        }
        return limpio;
    }
}
