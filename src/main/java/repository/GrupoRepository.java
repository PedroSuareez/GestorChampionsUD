package repository;

import model.Grupo;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GrupoRepository {

    // ── Listar grupos de un torneo ────────────────────────────
    public List<Grupo> listarPorTorneo(int idTorneo) {
        List<Grupo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, id_torneo FROM Grupo "
                   + "WHERE id_torneo = ? ORDER BY nombre";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Insertar ──────────────────────────────────────────────
    public boolean insertar(Grupo g) {
        String sql = "INSERT INTO Grupo (nombre, id_torneo) VALUES (?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, g.getNombre());
            ps.setInt   (2, g.getIdTorneo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mapear ResultSet → Grupo ──────────────────────────────
    private Grupo mapear(ResultSet rs) throws SQLException {
        return new Grupo(
            rs.getInt   ("id"),
            rs.getString("nombre"),
            rs.getInt   ("id_torneo")
        );
    }
    
    public int contarEquiposPorGrupo(int idGrupo) {
        String sql = "SELECT COUNT(*) FROM Equipo WHERE id_grupo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrupo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public boolean equipoYaEstaEnGrupo(int idGrupo, int idEquipo) {
        String sql = "SELECT COUNT(*) FROM grupo_equipo WHERE id_grupo = ? AND id_equipo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrupo);
            ps.setInt(2, idEquipo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean agregarEquipoAGrupo(int idGrupo, int idEquipo) {
        String sql = "INSERT INTO grupo_equipo (id_grupo, id_equipo) VALUES (?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrupo);
            ps.setInt(2, idEquipo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public int contarPorTorneo(int idTorneo) {
        String sql = "SELECT COUNT(*) FROM Grupo WHERE id_torneo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    
}