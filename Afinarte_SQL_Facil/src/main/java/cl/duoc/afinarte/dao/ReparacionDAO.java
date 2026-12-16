package cl.duoc.afinarte.dao;

import cl.duoc.afinarte.model.Propietario;
import cl.duoc.afinarte.model.ReparacionInstrumento;
import java.util.List;

public interface ReparacionDAO {
    List<ReparacionInstrumento> listar();
    List<Propietario> listarPropietarios();
    void agregar(ReparacionInstrumento reparacion, boolean propietarioNuevo);
    void actualizar(ReparacionInstrumento reparacion, boolean propietarioNuevo);
    void eliminar(String codigo);
}
