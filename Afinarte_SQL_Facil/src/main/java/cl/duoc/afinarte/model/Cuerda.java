package cl.duoc.afinarte.model;

import java.time.LocalDate;

public class Cuerda extends ReparacionInstrumento {
    private final Familia familia;
    private final int piezasReemplazadas;

    public Cuerda(String codigo, String descripcion, LocalDate fecha, Propietario propietario,
                  Estado estado, Familia familia, int piezasReemplazadas) {
        super(codigo, descripcion, fecha, propietario, estado);
        if (familia == null) throw new IllegalArgumentException("Selecciona la familia del instrumento.");
        if (piezasReemplazadas < 0 || piezasReemplazadas > 5) {
            throw new IllegalArgumentException("Las piezas reemplazadas deben estar entre 0 y 5.");
        }
        this.familia = familia;
        this.piezasReemplazadas = piezasReemplazadas;
    }

    public Familia getFamilia() { return familia; }
    public int getPiezasReemplazadas() { return piezasReemplazadas; }
    @Override public String getTipo() { return "Cuerda"; }

    @Override public int calcularValor() {
        int valor = 10000 + 4000 * piezasReemplazadas;
        if (familia == Familia.CELLO) valor += 3000;
        return valor;
    }
}
