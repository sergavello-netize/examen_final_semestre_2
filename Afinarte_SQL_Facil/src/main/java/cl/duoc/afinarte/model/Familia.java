package cl.duoc.afinarte.model;

public enum Familia {
    GUITARRA("Guitarra"), VIOLIN("Violín"), CELLO("Cello");

    private final String texto;
    Familia(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
