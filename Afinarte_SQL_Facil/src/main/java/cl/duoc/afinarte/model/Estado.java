package cl.duoc.afinarte.model;

public enum Estado {
    REGISTRADO("Registrado"), EN_PROCESO("En proceso"), LISTO("Listo"), CERRADO("Cerrado");

    private final String texto;
    Estado(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
