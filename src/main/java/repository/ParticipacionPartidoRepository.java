package repository;
import model.ParticipacionPartido;
import util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParticipacionPartidoRepository {

    // Insertar una participación (LOCAL o VISITANTE)
    public boolean insertar(int idPartido, int idEquipo, int idRol) {
        String sql = "INSERT INTO ParticipacionPartido "
                   + "(id_partido, id_equipo, id_rol, clasificado) "
                   + "VALUES (?, ?, ?, 0)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartido);
            ps.setInt(2, idEquipo);
            ps.setInt(3, idRol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Obtener id del equipo local de un partido
    public int getIdEquipoLocal(int idPartido) {
        return getIdEquipoPorRol(idPartido, 1);
    }

    // Obtener id del equipo visitante de un partido
    public int getIdEquipoVisitante(int idPartido) {
        return getIdEquipoPorRol(idPartido, 2);
    }

    private int getIdEquipoPorRol(int idPartido, int idRol) {
        String sql = "SELECT id_equipo FROM ParticipacionPartido "
                   + "WHERE id_partido = ? AND id_rol = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartido);
            ps.setInt(2, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id_equipo");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Verificar si ya existe un partido entre dos equipos
    public boolean existePartido(int idEquipo1, int idEquipo2,
                                  int idTorneo, String fase) {
        String sql = "SELECT COUNT(*) FROM ParticipacionPartido pp1 "
                   + "JOIN ParticipacionPartido pp2 ON pp1.id_partido = pp2.id_partido "
                   + "JOIN Partido p ON pp1.id_partido = p.id "
                   + "JOIN FasePartido fp ON p.id_fase = fp.id "
                   + "WHERE pp1.id_equipo = ? AND pp2.id_equipo = ? "
                   + "AND p.id_torneo = ? AND fp.fase = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, idEquipo1);
            ps.setInt   (2, idEquipo2);
            ps.setInt   (3, idTorneo);
            ps.setString(4, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Marcar clasificado
    public boolean marcarClasificado(int idPartido, int idEquipo, boolean clasificado) {
        String sql = "UPDATE ParticipacionPartido SET clasificado = ? "
                   + "WHERE id_partido = ? AND id_equipo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clasificado ? 1 : 0);
            ps.setInt(2, idPartido);
            ps.setInt(3, idEquipo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Listar clasificados de un torneo por fase
    public List<Integer> getClasificados(int idTorneo, String fase) {
        List<Integer> lista = new ArrayList<>();
        String sql = "SELECT pp.id_equipo "
                   + "FROM ParticipacionPartido pp "
                   + "JOIN Partido p ON pp.id_partido = p.id "
                   + "JOIN FasePartido fp ON p.id_fase = fp.id "
                   + "WHERE p.id_torneo = ? AND fp.fase = ? "
                   + "AND pp.clasificado = 1 "
                   + "ORDER BY pp.id_equipo";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(rs.getInt("id_equipo"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}
