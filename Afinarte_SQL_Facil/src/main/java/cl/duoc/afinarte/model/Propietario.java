package cl.duoc.afinarte.model;

import java.util.Locale;

public class Propietario {
    private final String codigo;
    private final String nombre;

    public Propietario(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank() || codigo.trim().length() > 30) {
            throw new IllegalArgumentException("El código ficticio del propietario debe tener de 1 a 30 caracteres.");
        }
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre del propietario debe tener de 1 a 100 caracteres.");
        }
        this.codigo = codigo.trim().toUpperCase(Locale.ROOT);
        if (this.codigo.length() > 30) throw new IllegalArgumentException("Código de propietario demasiado largo.");
        this.nombre = nombre.trim();
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }

    @Override public String toString() { return nombre + " (" + codigo + ")"; }
}
