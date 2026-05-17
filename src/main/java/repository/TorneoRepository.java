package repository;

import model.Torneo;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TorneoRepository {

    // ── Listar todos los torneos ──────────────────────────────
    public List<Torneo> listarTodos() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, anio, estado FROM Torneo ORDER BY anio DESC";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Torneo buscarPorId(int id) {
        String sql = "SELECT id, nombre, anio, estado FROM Torneo WHERE id = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ── Insertar ──────────────────────────────────────────────
    public boolean insertar(Torneo t) {
        String sql = "INSERT INTO Torneo (nombre, anio, estado) VALUES (?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, t.getNombre());
            ps.setInt   (2, t.getAnio());
            ps.setString(3, t.getEstado());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Cambiar estado (Activo ↔ Finalizado) ──────────────────
    public boolean cambiarEstado(int id, String nuevoEstado) {
        String sql = "UPDATE Torneo SET estado = ? WHERE id = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt   (2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mapear ResultSet → Torneo ─────────────────────────────
    private Torneo mapear(ResultSet rs) throws SQLException {
        return new Torneo(
            rs.getInt   ("id"),
            rs.getString("nombre"),
            rs.getInt   ("anio"),
            rs.getString("estado")
        );
    }
}