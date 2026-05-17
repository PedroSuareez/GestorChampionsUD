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
        String sql = "SELECT id, nombre, apellido, numero_camiseta, posicion, id_equipo, activo "
                   + "FROM Jugador WHERE id_equipo = ? ORDER BY numero_camiseta";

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
        String sql = "SELECT id, nombre, apellido, numero_camiseta, posicion, id_equipo, activo "
                   + "FROM Jugador "
                   + "WHERE (id_equipo = ? OR id_equipo = ?) AND activo = 1 "
                   + "ORDER BY id_equipo, numero_camiseta";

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
        String sql = "INSERT INTO Jugador (nombre, apellido, numero_camiseta, posicion, id_equipo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, j.getNombre());
            ps.setString(2, j.getApellido());
            ps.setInt   (3, j.getNumeroCamiseta());
            ps.setString(4, j.getPosicion());
            ps.setInt   (5, j.getIdEquipo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Marcar como inactivo (Regla 13) ──────────────────────
    public boolean desactivar(int id) {
        String sql = "UPDATE Jugador SET activo = 0 WHERE id = ?";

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
        return new Jugador(
            rs.getInt    ("id"),
            rs.getString ("nombre"),
            rs.getString ("apellido"),
            rs.getInt    ("numero_camiseta"),
            rs.getString ("posicion"),
            rs.getInt    ("id_equipo"),
            rs.getBoolean("activo")
        );
    }
    
    public Jugador buscarPorId(int id) {
        String sql = "SELECT id, nombre, apellido, numero_camiseta, posicion, id_equipo, activo "
                   + "FROM Jugador WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    
}