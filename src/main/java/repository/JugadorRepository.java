package repository;

import model.Jugador;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JugadorRepository {

    // ── Listar jugadores de un equipo ─────────────────────────
    public List<Jugador> listarPorEquipo(int idEquipo) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT j.id, j.nombre, j.apellido, j.numero_camiseta, "
                   + "       j.id_posicion, p.posicion, j.id_equipo, j.id_estado, er.estado_registro "
                   + "FROM Jugador j "
                   + "JOIN Posicion p ON j.id_posicion = p.id "
                   + "JOIN EstadoRegistro er ON j.id_estado = er.id "
                   + "WHERE j.id_equipo = ? ORDER BY j.numero_camiseta";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Listar jugadores de los dos equipos de un partido ─────
    // Regla 5: solo aparecen jugadores de los equipos participantes
    public List<Jugador> listarPorPartido(int idEquipoLocal, int idEquipoVisitante) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT j.id, j.nombre, j.apellido, j.numero_camiseta, "
                   + "       j.id_posicion, p.posicion, j.id_equipo, j.id_estado, er.estado_registro, "
                   + "       e.nombre AS nombre_equipo " // ← NUEVO
                   + "FROM Jugador j "
                   + "JOIN Posicion p ON j.id_posicion = p.id "
                   + "JOIN EstadoRegistro er ON j.id_estado = er.id "
                   + "JOIN Equipo e ON j.id_equipo = e.id " // ← NUEVO
                   + "WHERE (j.id_equipo = ? OR j.id_equipo = ?) AND j.id_estado = 1 "
                   + "ORDER BY j.id_equipo, j.numero_camiseta";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEquipoLocal);
            ps.setInt(2, idEquipoVisitante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Insertar ──────────────────────────────────────────────
    public boolean insertar(Jugador j) {
        // MIGRADO: posicion String → id_posicion INT
        String sql = "INSERT INTO Jugador (nombre, apellido, numero_camiseta, id_posicion, id_equipo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, j.getNombre());
            ps.setString(2, j.getApellido());
            ps.setInt   (3, j.getNumeroCamiseta());
            ps.setInt   (4, j.getIdPosicion());
            ps.setInt   (5, j.getIdEquipo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Marcar como inactivo (Regla 13) ──────────────────────
    public boolean desactivar(int id) {
        // MIGRADO: activo = 0 → id_estado = 2
        String sql = "UPDATE Jugador SET id_estado = 2 WHERE id = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mapear ResultSet → Jugador ────────────────────────────
    private Jugador mapear(ResultSet rs) throws SQLException {
        Jugador j = new Jugador();
        j.setId            (rs.getInt    ("id"));
        j.setNombre        (rs.getString ("nombre"));
        j.setApellido      (rs.getString ("apellido"));
        j.setNumeroCamiseta(rs.getInt    ("numero_camiseta"));
        j.setIdPosicion    (rs.getInt    ("id_posicion"));
        j.setPosicion      (rs.getString ("posicion"));
        j.setIdEquipo      (rs.getInt    ("id_equipo"));
        j.setIdEstado      (rs.getInt    ("id_estado"));
        try {
            j.setNombreEquipo(rs.getString("nombre_equipo"));
        } catch (SQLException ignored) {}
        return j;
    }

    public Jugador buscarPorId(int id) {
        String sql = "SELECT j.id, j.nombre, j.apellido, j.numero_camiseta, "
                   + "       j.id_posicion, p.posicion, j.id_equipo, j.id_estado, er.estado_registro "
                   + "FROM Jugador j "
                   + "JOIN Posicion p ON j.id_posicion = p.id "
                   + "JOIN EstadoRegistro er ON j.id_estado = er.id "
                   + "WHERE j.id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean reactivar(int id) {
        // MIGRADO: activo = 1 → id_estado = 1
        String sql = "UPDATE Jugador SET id_estado = 1 WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}