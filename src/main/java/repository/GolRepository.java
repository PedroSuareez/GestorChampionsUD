package repository;

import model.Gol;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GolRepository {

    // ── Listar goles de un partido ────────────────────────────
    public List<Gol> listarPorPartido(int idPartido) {
        List<Gol> lista = new ArrayList<>();
        String sql = "SELECT g.id, g.id_partido, g.id_jugador, g.minuto, "
                + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador, "
                + "       e.nombre AS nombre_equipo "  // ← NUEVO
                + "FROM Gol g "
                + "JOIN Jugador j ON g.id_jugador = j.id "
                + "JOIN Equipo e ON j.id_equipo = e.id " // ← NUEVO
                + "WHERE g.id_partido = ? "
                + "ORDER BY g.minuto";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPartido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Ranking de goleadores del torneo (usa la vista) ───────
    public ResultSet rankingGoleadores(int idTorneo) throws SQLException {
        String sql = "SELECT * FROM v_goleadores "
                   + "JOIN Equipo e ON v_goleadores.equipo = e.nombre "
                   + "JOIN Grupo  g ON e.id_grupo = g.id "
                   + "WHERE g.id_torneo = ?";

        Connection con = Conexion.obtener();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idTorneo);
        return ps.executeQuery();
    }

    // ── Insertar gol (Regla 5 — validada en Service) ──────────
    public boolean insertar(Gol g) {
        String sql = "INSERT INTO Gol (id_partido, id_jugador, minuto) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, g.getIdPartido());
            ps.setInt(2, g.getIdJugador());
            ps.setInt(3, g.getMinuto());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mapear ResultSet → Gol ────────────────────────────────
    private Gol mapear(ResultSet rs) throws SQLException {
        Gol g = new Gol();
        g.setId           (rs.getInt   ("id"));
        g.setIdPartido    (rs.getInt   ("id_partido"));
        g.setIdJugador    (rs.getInt   ("id_jugador"));
        g.setMinuto       (rs.getInt   ("minuto"));
        g.setNombreJugador(rs.getString("nombre_jugador"));
        g.setNombreEquipo(rs.getString("nombre_equipo")); // ← NUEVO
        return g;
    }
    // ── Contar goles de un equipo en un partido ─────────────
    public int contarPorEquipoYPartido(int idPartido, int idEquipo) {
        String sql = "SELECT COUNT(*) FROM Gol g "
                   + "JOIN Jugador j ON g.id_jugador = j.id "
                   + "WHERE g.id_partido = ? AND j.id_equipo = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPartido);
            ps.setInt(2, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    
    public boolean eliminar(int idGol) {
        String sql = "DELETE FROM Gol WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idGol);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    
    public List<model.Goleador> rankingGoleadoresPorTorneo(int idTorneo) {
        List<model.Goleador> lista = new ArrayList<>();
        String sql = "SELECT j.id, j.nombre, j.apellido, e.nombre AS equipo, "
                   + "COUNT(*) AS goles "
                   + "FROM Gol g "
                   + "JOIN Jugador j ON g.id_jugador = j.id "
                   + "JOIN Equipo e ON j.id_equipo = e.id "
                   + "JOIN Grupo gr ON e.id_grupo = gr.id "
                   + "JOIN Partido p ON g.id_partido = p.id "
                   + "WHERE gr.id_torneo = ? "
                   + "GROUP BY j.id, j.nombre, j.apellido, e.nombre "
                   + "HAVING COUNT(*) > 2 "
                   + "ORDER BY goles DESC, j.apellido ASC";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.Goleador g = new model.Goleador();
                    g.setId(rs.getInt("id"));
                    g.setNombre(rs.getString("nombre"));
                    g.setApellido(rs.getString("apellido"));
                    g.setEquipo(rs.getString("equipo"));
                    g.setGoles(rs.getInt("goles"));
                    lista.add(g);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
    
    public List<Object[]> equiposMasGoleadores(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT e.nombre, COUNT(g.id) AS goles "
                   + "FROM Equipo e "
                   + "JOIN Jugador j ON j.id_equipo = e.id "
                   + "JOIN Gol g ON g.id_jugador = j.id "
                   + "JOIN Partido p ON g.id_partido = p.id "
                   + "JOIN Grupo gr ON e.id_grupo = gr.id "
                   + "WHERE gr.id_torneo = ? "
                   + "GROUP BY e.id, e.nombre "
                   + "ORDER BY goles DESC";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
    
    
    public List<Object[]> equiposMenosGoleados(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        // Contar goles RECIBIDOS = goles anotados por jugadores del equipo CONTRARIO
        String sql = "SELECT e.nombre, COUNT(g.id) AS recibidos "
                   + "FROM Equipo e "
                   + "JOIN ParticipacionPartido pp ON pp.id_equipo = e.id "
                   + "JOIN Partido p ON pp.id_partido = p.id "
                   + "JOIN ParticipacionPartido pp2 ON pp2.id_partido = p.id AND pp2.id_equipo != e.id "
                   + "JOIN Jugador j ON j.id_equipo = pp2.id_equipo "
                   + "JOIN Gol g ON g.id_jugador = j.id AND g.id_partido = p.id "
                   + "JOIN Grupo gr ON e.id_grupo = gr.id "
                   + "WHERE gr.id_torneo = ? "
                   + "GROUP BY e.id, e.nombre "
                   + "ORDER BY recibidos ASC";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
    
    public int contarPorJugador(int idJugador) {
        String sql = "SELECT COUNT(*) FROM Gol WHERE id_jugador = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idJugador);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
 // ── Contar total de goles del torneo ──────────────────────────
    public int contarPorTorneo(int idTorneo) {
        String sql = "SELECT COUNT(*) FROM Gol g "
                   + "JOIN Jugador j ON g.id_jugador = j.id "
                   + "JOIN Equipo e ON j.id_equipo = e.id "
                   + "JOIN Grupo gr ON e.id_grupo = gr.id "
                   + "WHERE gr.id_torneo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}