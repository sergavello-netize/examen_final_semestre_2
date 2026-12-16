package cl.duoc.afinarte.repository;

import cl.duoc.afinarte.config.Variantes;
import cl.duoc.afinarte.dao.ReparacionDAO;
import cl.duoc.afinarte.model.*;
import java.util.List;

// Reglas de negocio: no contiene SQL ni controles JavaFX.
public class ReparacionRepository {
    private final ReparacionDAO dao;
    private final Variantes variantes;

    public ReparacionRepository(ReparacionDAO dao, Variantes variantes) {
        this.dao = dao;
        this.variantes = variantes;
    }

    public List<ReparacionInstrumento> listar() { return dao.listar(); }
    public List<Propietario> listarPropietarios() { return dao.listarPropietarios(); }

    public void agregar(ReparacionInstrumento nueva, boolean propietarioNuevo) {
        List<ReparacionInstrumento> lista = dao.listar();
        if (buscar(lista, nueva.getCodigo()) != null) throw new IllegalArgumentException("El código ya existe.");
        if (nueva.getEstado() != Estado.REGISTRADO) throw new IllegalArgumentException("Una reparación nueva debe comenzar en Registrado.");
        validarPropietario(nueva, propietarioNuevo);
        validarLimites(nueva, lista);
        dao.agregar(nueva, propietarioNuevo);
    }

    public void actualizar(ReparacionInstrumento nueva, boolean propietarioNuevo) {
        List<ReparacionInstrumento> lista = dao.listar();
        ReparacionInstrumento anterior = buscar(lista, nueva.getCodigo());
        if (anterior == null) throw new IllegalArgumentException("La reparación ya no existe.");
        if (variantes.esRegla("R1")) {
            if (anterior.getEstado() == Estado.CERRADO) throw new IllegalArgumentException("Una reparación cerrada no puede editarse.");
            int avance = nueva.getEstado().ordinal() - anterior.getEstado().ordinal();
            if (avance < 0 || avance > 1) throw new IllegalArgumentException("Solo puedes conservar el estado o avanzar al siguiente.");
        }
        validarPropietario(nueva, propietarioNuevo);
        validarLimites(nueva, lista);
        dao.actualizar(nueva, propietarioNuevo);
    }

    public void eliminar(String codigo) {
        ReparacionInstrumento anterior = buscar(dao.listar(), codigo);
        if (anterior == null) throw new IllegalArgumentException("La reparación ya no existe.");
        if (variantes.esRegla("R1") && anterior.getEstado() == Estado.CERRADO) {
            throw new IllegalArgumentException("Una reparación cerrada no puede eliminarse.");
        }
        dao.eliminar(codigo);
    }

    private ReparacionInstrumento buscar(List<ReparacionInstrumento> lista, String codigo) {
        for (ReparacionInstrumento reparacion : lista) {
            if (reparacion.getCodigo().equals(codigo)) return reparacion;
        }
        return null;
    }

    private void validarPropietario(ReparacionInstrumento reparacion, boolean nuevo) {
        boolean existe = false;
        for (Propietario propietario : dao.listarPropietarios()) {
            if (propietario.getCodigo().equalsIgnoreCase(reparacion.getPropietario().getCodigo())) {
                existe = true;
                break;
            }
        }
        if (nuevo && existe) throw new IllegalArgumentException("El código del propietario ya existe. Selecciónalo en la lista.");
        if (!nuevo && !existe) throw new IllegalArgumentException("El propietario ya no existe. Vuelve a abrir el formulario.");
    }

    private void validarLimites(ReparacionInstrumento nueva, List<ReparacionInstrumento> lista) {
        int cantidadPropietario = 0;
        int cantidadActivas = 0;
        for (ReparacionInstrumento reparacion : lista) {
            // En una edición no contamos dos veces la misma reparación.
            if (reparacion.getCodigo().equals(nueva.getCodigo())) continue;
            if (reparacion.getPropietario().getCodigo().equals(nueva.getPropietario().getCodigo())) cantidadPropietario++;
            if (reparacion.getTipo().equals(nueva.getTipo()) && reparacion.getEstado() != Estado.CERRADO) cantidadActivas++;
        }
        if (variantes.esRegla("R2") && cantidadPropietario >= 5) {
            throw new IllegalArgumentException("El propietario ya tiene 5 reparaciones.");
        }
        if (variantes.esRegla("R3") && nueva.getEstado() != Estado.CERRADO && cantidadActivas >= 8) {
            throw new IllegalArgumentException("Ya existen 8 reparaciones activas de tipo " + nueva.getTipo() + ".");
        }
    }

    // Se calcula con la lista completa, no con el resultado de la búsqueda.
    public int calcularValorFinal(ReparacionInstrumento reparacion, List<ReparacionInstrumento> lista) {
        int valor = reparacion.calcularValor();
        if (variantes.esRegla("R4")) {
            int cantidad = 0;
            for (ReparacionInstrumento otra : lista) {
                if (otra.getPropietario().getCodigo().equals(reparacion.getPropietario().getCodigo())) cantidad++;
            }
            if (cantidad >= 3) valor = valor * 90 / 100;
        }
        return valor;
    }
}
