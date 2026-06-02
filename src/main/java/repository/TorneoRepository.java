package repository;
import model.Torneo;
import util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TorneoRepository {

    public List<Torneo> listarTodos() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT t.id, t.nombre, t.anio, et.estado_torneo AS estado, "
                   + "       t.cantidad_equipos_por_grupo, t.numero_grupos "
                   + "FROM Torneo t "
                   + "JOIN EstadoTorneo et ON t.id_estado = et.id "
                   + "ORDER BY t.anio DESC";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Torneo buscarPorId(int id) {
        String sql = "SELECT t.id, t.nombre, t.anio, et.estado_torneo AS estado, "
                   + "       t.cantidad_equipos_por_grupo, t.numero_grupos "
                   + "FROM Torneo t "
                   + "JOIN EstadoTorneo et ON t.id_estado = et.id "
                   + "WHERE t.id = ?";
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

    public boolean insertar(Torneo t) {
        // id_estado = 1 siempre al crear (Activo)
        String sql = "INSERT INTO Torneo (nombre, anio, id_estado, "
                   + "cantidad_equipos_por_grupo, numero_grupos) "
                   + "VALUES (?, ?, 1, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setInt   (2, t.getAnio());
            ps.setObject(3, t.getCantidadEquiposPorGrupo());
            ps.setObject(4, t.getNumeroGrupos());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cambiarEstado(int id, String nuevoEstado) {
        // Busca el id del estado por nombre y actualiza
        String sql = "UPDATE Torneo t "
                   + "JOIN EstadoTorneo et ON et.estado_torneo = ? "
                   + "SET t.id_estado = et.id "
                   + "WHERE t.id = ?";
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

    private Torneo mapear(ResultSet rs) throws SQLException {
        Torneo t = new Torneo(
            rs.getInt   ("id"),
            rs.getString("nombre"),
            rs.getInt   ("anio"),
            rs.getString("estado")
        );
        t.setCantidadEquiposPorGrupo((Integer) rs.getObject("cantidad_equipos_por_grupo"));
        t.setNumeroGrupos           ((Integer) rs.getObject("numero_grupos"));
        return t;
    }
    
    
    public boolean eliminar(int id) {
        // Orden: de las hojas hacia la raíz del árbol de FKs
        String[] dependencias = {
            // 1. Goles y Tarjetas dependen de Partido y Jugador
            "DELETE FROM Gol WHERE id_partido IN (SELECT id FROM Partido WHERE id_torneo = ?)",
            "DELETE FROM Tarjeta WHERE id_partido IN (SELECT id FROM Partido WHERE id_torneo = ?)",
            // 2. ParticipacionPartido depende de Partido
            "DELETE FROM ParticipacionPartido WHERE id_partido IN (SELECT id FROM Partido WHERE id_torneo = ?)",
            // 3. Partido depende de Torneo directamente
            "DELETE FROM Partido WHERE id_torneo = ?",
            // 4. Jugador depende de Equipo, Equipo depende de Grupo
            "DELETE FROM Jugador WHERE id_equipo IN (SELECT id FROM Equipo WHERE id_grupo IN (SELECT id FROM Grupo WHERE id_torneo = ?))",
            // 5. Equipo depende de Grupo
            "DELETE FROM Equipo WHERE id_grupo IN (SELECT id FROM Grupo WHERE id_torneo = ?)",
            // 6. Grupo depende de Torneo
            "DELETE FROM Grupo WHERE id_torneo = ?",
            // 7. Finalmente el Torneo
            "DELETE FROM Torneo WHERE id = ?"
        };

        Connection con = null;
        try {
            con = Conexion.obtener();
            con.setAutoCommit(false);
            for (String sql : dependencias) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (con != null) try { con.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }
    
    public boolean validarPassword(int idUsuario, String passwordIngresada) {
        String sql = "SELECT COUNT(*) FROM Usuario WHERE id = ? AND password_hash = SHA2(?, 256)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, passwordIngresada);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}