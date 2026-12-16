package cl.duoc.afinarte.dao;

import cl.duoc.afinarte.config.ConexionBD;
import cl.duoc.afinarte.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReparacionJdbcDAO implements ReparacionDAO {
    @Override
    public List<ReparacionInstrumento> listar() {
        List<ReparacionInstrumento> lista = new ArrayList<>();
        String sql = """
                SELECT r.codigo, r.descripcion, r.fecha_registro, r.estado, r.tipo,
                       r.familia, r.piezas_reemplazadas, r.material, r.llaves_revisadas,
                       p.codigo AS propietario_codigo, p.nombre AS propietario_nombre
                FROM reparacion r JOIN propietario p ON r.propietario_codigo = p.codigo
                ORDER BY r.codigo
                """;
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) lista.add(crearReparacion(resultado));
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar las reparaciones: " + e.getMessage(), e);
        }
    }

    private ReparacionInstrumento crearReparacion(ResultSet resultado) throws SQLException {
        String codigo = resultado.getString("codigo");
        String descripcion = resultado.getString("descripcion");
        LocalDate fecha = resultado.getDate("fecha_registro").toLocalDate();
        Estado estado = Estado.valueOf(resultado.getString("estado"));
        Propietario propietario = new Propietario(resultado.getString("propietario_codigo"),
                resultado.getString("propietario_nombre"));
        String tipo = resultado.getString("tipo");
        if ("CUERDA".equals(tipo)) {
            Familia familia = Familia.valueOf(resultado.getString("familia"));
            int piezas = resultado.getInt("piezas_reemplazadas");
            return new Cuerda(codigo, descripcion, fecha, propietario, estado, familia, piezas);
        } else if ("VIENTO".equals(tipo)) {
            Material material = Material.valueOf(resultado.getString("material"));
            int llaves = resultado.getInt("llaves_revisadas");
            return new Viento(codigo, descripcion, fecha, propietario, estado, material, llaves);
        }
        throw new SQLException("Tipo de instrumento desconocido: " + tipo);
    }

    @Override
    public List<Propietario> listarPropietarios() {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre FROM propietario ORDER BY nombre, codigo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                lista.add(new Propietario(resultado.getString("codigo"), resultado.getString("nombre")));
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar los propietarios: " + e.getMessage(), e);
        }
    }

    @Override
    public void agregar(ReparacionInstrumento reparacion, boolean propietarioNuevo) {
        String sql = """
                INSERT INTO reparacion (descripcion, fecha_registro, propietario_codigo, estado,
                    tipo, familia, piezas_reemplazadas, material, llaves_revisadas, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        guardar(sql, reparacion, propietarioNuevo, "registrar");
    }

    @Override
    public void actualizar(ReparacionInstrumento reparacion, boolean propietarioNuevo) {
        String sql = """
                UPDATE reparacion SET descripcion = ?, fecha_registro = ?, propietario_codigo = ?,
                    estado = ?, tipo = ?, familia = ?, piezas_reemplazadas = ?, material = ?, llaves_revisadas = ?
                WHERE codigo = ?
                """;
        guardar(sql, reparacion, propietarioNuevo, "actualizar");
    }

    // Transacción: si falla la reparación, tampoco se crea el propietario nuevo.
    private void guardar(String sql, ReparacionInstrumento reparacion, boolean propietarioNuevo, String operacion) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                if (propietarioNuevo) insertarPropietario(conexion, reparacion.getPropietario());
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    completarDatos(sentencia, reparacion);
                    sentencia.setString(10, reparacion.getCodigo());
                    if (sentencia.executeUpdate() != 1) throw new SQLException("Se esperaba afectar exactamente una reparación.");
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                try { conexion.rollback(); } catch (SQLException errorRollback) { e.addSuppressed(errorRollback); }
                throw e;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo " + operacion + " la reparación: " + e.getMessage(), e);
        }
    }

    private void insertarPropietario(Connection conexion, Propietario propietario) throws SQLException {
        String sql = "INSERT INTO propietario (codigo, nombre) VALUES (?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, propietario.getCodigo());
            sentencia.setString(2, propietario.getNombre());
            if (sentencia.executeUpdate() != 1) throw new SQLException("No se pudo registrar el propietario.");
        }
    }

    // INSERT y UPDATE tienen los mismos primeros nueve parámetros.
    private void completarDatos(PreparedStatement sentencia, ReparacionInstrumento reparacion) throws SQLException {
        sentencia.setString(1, reparacion.getDescripcion());
        sentencia.setDate(2, Date.valueOf(reparacion.getFechaRegistro()));
        sentencia.setString(3, reparacion.getPropietario().getCodigo());
        sentencia.setString(4, reparacion.getEstado().name());
        if (reparacion instanceof Cuerda cuerda) {
            sentencia.setString(5, "CUERDA");
            sentencia.setString(6, cuerda.getFamilia().name());
            sentencia.setInt(7, cuerda.getPiezasReemplazadas());
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setNull(9, Types.INTEGER);
        } else if (reparacion instanceof Viento viento) {
            sentencia.setString(5, "VIENTO");
            sentencia.setNull(6, Types.VARCHAR);
            sentencia.setNull(7, Types.INTEGER);
            sentencia.setString(8, viento.getMaterial().name());
            sentencia.setInt(9, viento.getLlavesRevisadas());
        } else {
            throw new SQLException("Tipo no soportado.");
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM reparacion WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() != 1) throw new SQLException("No se encontró la reparación.");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la reparación: " + e.getMessage(), e);
        }
    }
}
