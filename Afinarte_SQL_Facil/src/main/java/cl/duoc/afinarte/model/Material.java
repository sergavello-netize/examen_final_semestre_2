package cl.duoc.afinarte.model;

public enum Material {
    MADERA("Madera"), METAL("Metal");

    private final String texto;
    Material(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
