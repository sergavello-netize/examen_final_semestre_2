import cl.duoc.afinarte.config.Variantes;
import cl.duoc.afinarte.dao.ReparacionDAO;
import cl.duoc.afinarte.model.*;
import cl.duoc.afinarte.repository.ReparacionRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Pruebas sin JavaFX ni servidor SQL. Ejecutar con Java 21.
public class PruebasAfinarte {
    static final Propietario P = new Propietario("PROP-001", "Grupo ficticio A");
    static final Propietario Q = new Propietario("PROP-002", "Grupo ficticio B");
    static int pruebas;
    static Cuerda cuerda(int n, Propietario p, Estado estado, Familia familia, int piezas) {
        return new Cuerda(String.format("MUS-%04d", n), "Reparación ficticia", LocalDate.of(2026, 1, 1), p, estado, familia, piezas);
    }
    static Viento viento(int n, Propietario p, Estado estado, Material material, int llaves) {
        return new Viento(String.format("MUS-%04d", n), "Reparación ficticia", LocalDate.of(2026, 1, 1), p, estado, material, llaves);
    }
    static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        pruebas++;
    }
    static void rechazar(Runnable accion) {
        try { accion.run(); throw new AssertionError("Debía rechazarse"); }
        catch (IllegalArgumentException e) { pruebas++; }
    }
    static class DaoPrueba implements ReparacionDAO {
        final List<ReparacionInstrumento> datos = new ArrayList<>();
        final List<Propietario> propietarios = new ArrayList<>(List.of(P, Q));
        public List<ReparacionInstrumento> listar() { return new ArrayList<>(datos); }
        public List<Propietario> listarPropietarios() { return new ArrayList<>(propietarios); }
        public void agregar(ReparacionInstrumento r, boolean nuevo) { if (nuevo) propietarios.add(r.getPropietario()); datos.add(r); }
        public void actualizar(ReparacionInstrumento r, boolean nuevo) { if (nuevo) propietarios.add(r.getPropietario()); eliminar(r.getCodigo()); datos.add(r); }
        public void eliminar(String codigo) { datos.removeIf(r -> r.getCodigo().equals(codigo)); }
    }
    public static void main(String[] args) {
        comprobar(cuerda(1,P,Estado.REGISTRADO,Familia.GUITARRA,2).calcularValor()==18000,"Guitarra");
        comprobar(cuerda(1,P,Estado.REGISTRADO,Familia.CELLO,3).calcularValor()==25000,"Cello");
        comprobar(cuerda(1,P,Estado.REGISTRADO,Familia.VIOLIN,0).calcularValor()==10000,"Violín");
        comprobar(viento(1,P,Estado.REGISTRADO,Material.MADERA,4).calcularValor()==28000,"Madera");
        comprobar(viento(1,P,Estado.REGISTRADO,Material.METAL,6).calcularValor()==29000,"Metal");
        comprobar(viento(1,P,Estado.REGISTRADO,Material.MADERA,24).calcularValor()==78000,"Máximo");
        rechazar(() -> cuerda(1,P,Estado.REGISTRADO,Familia.CELLO,6));
        rechazar(() -> cuerda(1,P,Estado.REGISTRADO,Familia.CELLO,-1));
        rechazar(() -> viento(1,P,Estado.REGISTRADO,Material.METAL,0));
        rechazar(() -> viento(1,P,Estado.REGISTRADO,Material.METAL,25));
        rechazar(() -> new Cuerda("123","X",LocalDate.now(),P,Estado.REGISTRADO,Familia.CELLO,1));
        rechazar(() -> new Cuerda("MUS-0001"," ",LocalDate.now(),P,Estado.REGISTRADO,Familia.CELLO,1));
        rechazar(() -> new Propietario("", "X"));
        DaoPrueba dao1 = new DaoPrueba();
        ReparacionRepository r1 = new ReparacionRepository(dao1,new Variantes("R1","I3"));
        r1.agregar(cuerda(1,P,Estado.REGISTRADO,Familia.GUITARRA,2),false);
        rechazar(() -> r1.agregar(cuerda(1,P,Estado.REGISTRADO,Familia.GUITARRA,2),false));
        rechazar(() -> r1.agregar(cuerda(2,P,Estado.LISTO,Familia.GUITARRA,2),false));
        rechazar(() -> r1.actualizar(cuerda(1,P,Estado.LISTO,Familia.GUITARRA,2),false));
        r1.actualizar(cuerda(1,P,Estado.EN_PROCESO,Familia.GUITARRA,2),false);
        rechazar(() -> r1.actualizar(cuerda(1,P,Estado.REGISTRADO,Familia.GUITARRA,2),false));
        r1.actualizar(cuerda(1,P,Estado.LISTO,Familia.GUITARRA,2),false);
        r1.actualizar(cuerda(1,P,Estado.CERRADO,Familia.GUITARRA,2),false);
        rechazar(() -> r1.eliminar("MUS-0001"));
        rechazar(() -> r1.actualizar(cuerda(1,P,Estado.CERRADO,Familia.GUITARRA,3),false));
        Propietario nuevo = new Propietario("PROP-003","Conjunto ficticio C");
        r1.agregar(viento(2,nuevo,Estado.REGISTRADO,Material.METAL,2),true);
        comprobar(dao1.propietarios.size()==3,"Nuevo propietario");
        rechazar(() -> r1.agregar(viento(3,nuevo,Estado.REGISTRADO,Material.METAL,2),true));
        r1.eliminar("MUS-0002");
        comprobar(r1.listar().size()==1,"Eliminar activo");
        DaoPrueba dao2 = new DaoPrueba();
        ReparacionRepository r2 = new ReparacionRepository(dao2,new Variantes("R2","I1"));
        for (int i=1;i<=5;i++) r2.agregar(cuerda(i,P,Estado.REGISTRADO,Familia.CELLO,1),false);
        rechazar(() -> r2.agregar(cuerda(6,P,Estado.REGISTRADO,Familia.CELLO,1),false));
        r2.actualizar(cuerda(5,P,Estado.LISTO,Familia.GUITARRA,1),false);
        r2.agregar(cuerda(6,Q,Estado.REGISTRADO,Familia.CELLO,1),false);
        rechazar(() -> r2.actualizar(cuerda(6,P,Estado.REGISTRADO,Familia.CELLO,1),false));
        r2.eliminar("MUS-0001");
        r2.actualizar(cuerda(6,P,Estado.REGISTRADO,Familia.CELLO,1),false);
        comprobar(r2.listar().size()==5,"R2 libera cupo");
        DaoPrueba dao3 = new DaoPrueba();
        ReparacionRepository r3 = new ReparacionRepository(dao3,new Variantes("R3","I2"));
        for (int i=1;i<=8;i++) { r3.agregar(cuerda(i,P,Estado.REGISTRADO,Familia.CELLO,1),false); r3.agregar(viento(i+100,Q,Estado.REGISTRADO,Material.METAL,1),false); }
        rechazar(() -> r3.agregar(cuerda(9,P,Estado.REGISTRADO,Familia.CELLO,1),false));
        rechazar(() -> r3.agregar(viento(109,Q,Estado.REGISTRADO,Material.METAL,1),false));
        r3.actualizar(cuerda(1,P,Estado.CERRADO,Familia.CELLO,1),false);
        r3.agregar(cuerda(9,P,Estado.REGISTRADO,Familia.CELLO,1),false);
        rechazar(() -> r3.actualizar(cuerda(1,P,Estado.REGISTRADO,Familia.CELLO,1),false));
        comprobar(r3.listar().size()==17,"R3 no cuenta cerrado");
        DaoPrueba dao4 = new DaoPrueba();
        ReparacionRepository r4 = new ReparacionRepository(dao4,new Variantes("R4","I4"));
        Cuerda a = cuerda(1,P,Estado.REGISTRADO,Familia.GUITARRA,2);
        r4.agregar(a,false); r4.agregar(cuerda(2,P,Estado.REGISTRADO,Familia.CELLO,3),false);
        comprobar(r4.calcularValorFinal(a,r4.listar())==18000,"Sin descuento");
        r4.agregar(viento(3,P,Estado.REGISTRADO,Material.MADERA,4),false);
        comprobar(r4.calcularValorFinal(a,r4.listar())==16200,"R4 descuento");
        comprobar(r4.calcularValorFinal(r4.listar().get(1),r4.listar())==22500,"R4 todos los asociados");
        r4.eliminar("MUS-0003");
        comprobar(r4.calcularValorFinal(a,r4.listar())==18000,"R4 desaparece descuento");
        System.out.println("Pruebas correctas: "+pruebas);
    }
}
