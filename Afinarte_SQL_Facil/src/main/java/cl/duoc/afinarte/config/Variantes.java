package cl.duoc.afinarte.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Variantes {
    private final String regla;
    private final String interfaz;

    public Variantes(String regla, String interfaz) {
        if (regla == null || !regla.matches("R[1-4]")) throw new IllegalArgumentException("Regla inválida: usa R1, R2, R3 o R4.");
        if (interfaz == null || !interfaz.matches("I[1-4]")) throw new IllegalArgumentException("Interfaz inválida: usa I1, I2, I3 o I4.");
        this.regla = regla;
        this.interfaz = interfaz;
    }

    public static Variantes cargar() throws IOException {
        Properties p = new Properties();
        try (InputStream archivo = Variantes.class.getResourceAsStream("/variantes.properties")) {
            if (archivo == null) throw new IOException("Falta variantes.properties.");
            p.load(archivo);
        }
        return new Variantes(p.getProperty("regla"), p.getProperty("interfaz"));
    }

    public String getRegla() { return regla; }
    public String getInterfaz() { return interfaz; }
    public boolean esRegla(String valor) { return regla.equals(valor); }
    public boolean esInterfaz(String valor) { return interfaz.equals(valor); }
}
