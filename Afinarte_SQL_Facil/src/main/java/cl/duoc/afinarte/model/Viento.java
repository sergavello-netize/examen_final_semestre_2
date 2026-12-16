package cl.duoc.afinarte.model;

import java.time.LocalDate;

public class Viento extends ReparacionInstrumento {
    private final Material material;
    private final int llavesRevisadas;

    public Viento(String codigo, String descripcion, LocalDate fecha, Propietario propietario,
                  Estado estado, Material material, int llavesRevisadas) {
        super(codigo, descripcion, fecha, propietario, estado);
        if (material == null) throw new IllegalArgumentException("Selecciona el material del instrumento.");
        if (llavesRevisadas < 1 || llavesRevisadas > 24) {
            throw new IllegalArgumentException("Las llaves revisadas deben estar entre 1 y 24.");
        }
        this.material = material;
        this.llavesRevisadas = llavesRevisadas;
    }

    public Material getMaterial() { return material; }
    public int getLlavesRevisadas() { return llavesRevisadas; }
    @Override public String getTipo() { return "Viento"; }

    @Override public int calcularValor() {
        int valor = 14000 + 2500 * llavesRevisadas;
        if (material == Material.MADERA) valor += 4000;
        return valor;
    }
}
