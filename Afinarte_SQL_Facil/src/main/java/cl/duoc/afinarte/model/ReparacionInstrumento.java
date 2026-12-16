package cl.duoc.afinarte.model;

import java.time.LocalDate;

// Clase padre: contiene únicamente los datos compartidos por ambos tipos.
public abstract class ReparacionInstrumento implements IValorizable {
    private final String codigo;
    private final String descripcion;
    private final LocalDate fechaRegistro;
    private final Propietario propietario;
    private final Estado estado;

    protected ReparacionInstrumento(String codigo, String descripcion, LocalDate fechaRegistro,
                                    Propietario propietario, Estado estado) {
        if (codigo == null || !codigo.matches("MUS-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato MUS-0001.");
        }
        if (descripcion == null || descripcion.isBlank() || descripcion.trim().length() > 200) {
            throw new IllegalArgumentException("La descripción debe tener de 1 a 200 caracteres.");
        }
        if (fechaRegistro == null) throw new IllegalArgumentException("Selecciona la fecha de registro.");
        if (propietario == null) throw new IllegalArgumentException("Selecciona o registra un propietario.");
        if (estado == null) throw new IllegalArgumentException("Selecciona un estado.");
        this.codigo = codigo;
        this.descripcion = descripcion.trim();
        this.fechaRegistro = fechaRegistro;
        this.propietario = propietario;
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public Propietario getPropietario() { return propietario; }
    public Estado getEstado() { return estado; }
    public abstract String getTipo();
    @Override public abstract int calcularValor();
}
