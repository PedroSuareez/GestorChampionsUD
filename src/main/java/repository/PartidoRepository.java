package repository;

import model.Partido;
import util.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PartidoRepository {

    // ── Listar partidos de un torneo por fase ─────────────────
    public List<Partido> listarPorTorneoYFase(int idTorneo, String fase) {
        List<Partido> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.id_equipo_local, p.id_equipo_visitante, "
                + "       p.fecha, p.goles_local, p.goles_visitante, "
                + "       p.fase, p.id_torneo, "
                + "       el.nombre AS nombre_local, "
                + "       ev.nombre AS nombre_visitante, "
                + "       gl.nombre AS grupo_local, "
                + "       gv.nombre AS grupo_visitante "
                + "FROM Partido p "
                + "JOIN Equipo el ON p.id_equipo_local = el.id "
                + "JOIN Equipo ev ON p.id_equipo_visitante = ev.id "
                + "JOIN Grupo gl ON el.id_grupo = gl.id "
                + "JOIN Grupo gv ON ev.id_grupo = gv.id "
                + "WHERE p.id_torneo = ? AND p.fase = ? "
                + "ORDER BY p.fecha";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt   (1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
            	while (rs.next()) lista.add(mapearConGrupos(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Partido buscarPorId(int id) {
        String sql = "SELECT p.id, p.id_equipo_local, p.id_equipo_visitante, "
                   + "       p.fecha, p.goles_local, p.goles_visitante, "
                   + "       p.fase, p.id_torneo, "
                   + "       el.nombre AS nombre_local, "
                   + "       ev.nombre AS nombre_visitante "
                   + "FROM Partido p "
                   + "JOIN Equipo el ON p.id_equipo_local     = el.id "
                   + "JOIN Equipo ev ON p.id_equipo_visitante = ev.id "
                   + "WHERE p.id = ?";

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

    // ── Insertar partido (Reglas 3, 4) ────────────────────────
    public boolean insertar(Partido p) {
        String sql = "INSERT INTO Partido "
                   + "(id_equipo_local, id_equipo_visitante, fecha, fase, id_torneo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt   (1, p.getIdEquipoLocal());
            ps.setInt   (2, p.getIdEquipoVisitante());
            ps.setDate  (3, Date.valueOf(p.getFecha()));
            ps.setString(4, p.getFase());
            ps.setInt   (5, p.getIdTorneo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            // Captura el error del trigger (torneo Finalizado)
            // o la violación del UNIQUE (partido duplicado)
            e.printStackTrace();
            return false;
        }
    }

    // ── Registrar resultado (Regla 7) ─────────────────────────
    public boolean registrarResultado(int idPartido, int golesLocal, int golesVisitante) {
        String sql = "UPDATE Partido "
                   + "SET goles_local = ?, goles_visitante = ? "
                   + "WHERE id = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, golesLocal);
            ps.setInt(2, golesVisitante);
            ps.setInt(3, idPartido);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            // Captura el error del trigger si el torneo está Finalizado
            e.printStackTrace();
            return false;
        }
    }

    // ── Verificar si todos los partidos de grupos tienen resultado
    // Regla 10: clasificados solo cuando todos tienen resultado
    public boolean todosConResultado(int idTorneo) {
        String sql = "SELECT COUNT(*) FROM Partido "
                   + "WHERE id_torneo = ? AND fase = 'GRUPOS' "
                   + "AND (goles_local IS NULL OR goles_visitante IS NULL)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ── Verificar si ya existe el partido entre ese par (Regla 4)
    public boolean existePartido(int idEquipoLocal, int idEquipoVisitante,
                                  int idTorneo, String fase) {
        String sql = "SELECT COUNT(*) FROM Partido "
                   + "WHERE ((id_equipo_local = ? AND id_equipo_visitante = ?) "
                   + "    OR (id_equipo_local = ? AND id_equipo_visitante = ?)) "
                   + "AND id_torneo = ? AND fase = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt   (1, idEquipoLocal);
            ps.setInt   (2, idEquipoVisitante);
            ps.setInt   (3, idEquipoVisitante);
            ps.setInt   (4, idEquipoLocal);
            ps.setInt   (5, idTorneo);
            ps.setString(6, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ── Mapear ResultSet → Partido ────────────────────────────
 // Mapear sin grupos (buscarPorId)
    private Partido mapear(ResultSet rs) throws SQLException {
        Partido p = new Partido();
        p.setId               (rs.getInt   ("id"));
        p.setIdEquipoLocal    (rs.getInt   ("id_equipo_local"));
        p.setIdEquipoVisitante(rs.getInt   ("id_equipo_visitante"));
        p.setFecha            (rs.getDate  ("fecha").toLocalDate());
        p.setFase             (rs.getString("fase"));
        p.setIdTorneo         (rs.getInt   ("id_torneo"));
        p.setNombreEquipoLocal    (rs.getString("nombre_local"));
        p.setNombreEquipoVisitante(rs.getString("nombre_visitante"));

        int gl = rs.getInt("goles_local");
        p.setGolesLocal(rs.wasNull() ? null : gl);

        int gv = rs.getInt("goles_visitante");
        p.setGolesVisitante(rs.wasNull() ? null : gv);
        return p;
    }

    // Mapear con grupos (listarPorTorneoYFase)
    private Partido mapearConGrupos(ResultSet rs) throws SQLException {
        Partido p = mapear(rs);
        p.setNombreGrupoLocal    (rs.getString("grupo_local"));
        p.setNombreGrupoVisitante(rs.getString("grupo_visitante"));
        return p;
    }
    
 // PartidoRepository
    public boolean actualizarFecha(int idPartido, LocalDate fecha) {
        String sql = "UPDATE Partido SET fecha = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, idPartido);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public LocalDate fechaUltimoPartidoGrupos(int idTorneo) {
        String sql = "SELECT MAX(fecha) FROM Partido "
                   + "WHERE id_torneo = ? AND fase = 'GRUPOS'";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getDate(1) != null)
                    return rs.getDate(1).toLocalDate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    
    
    public List<Partido> listarConResultadoPorFase(int idTorneo, String fase) {
        List<Partido> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.id_equipo_local, p.id_equipo_visitante, "
                   + "       p.fecha, p.goles_local, p.goles_visitante, "
                   + "       p.fase, p.id_torneo, "
                   + "       el.nombre AS nombre_local, "
                   + "       ev.nombre AS nombre_visitante "
                   + "FROM Partido p "
                   + "JOIN Equipo el ON p.id_equipo_local = el.id "
                   + "JOIN Equipo ev ON p.id_equipo_visitante = ev.id "
                   + "WHERE p.id_torneo = ? AND p.fase = ? "
                   + "AND p.goles_local IS NOT NULL "
                   + "ORDER BY p.id";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public int contarPartidosPorFase(int idTorneo, String fase) {
        String sql = "SELECT COUNT(*) FROM Partido "
                   + "WHERE id_torneo = ? AND fase = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    
    
    public LocalDate fechaUltimoPartidoPorFase(int idTorneo, String fase) {
        String sql = "SELECT MAX(fecha) FROM Partido "
                   + "WHERE id_torneo = ? AND fase = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getDate(1) != null)
                    return rs.getDate(1).toLocalDate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    
    public List<Object[]> partidosConMasGoles(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT el.nombre, ev.nombre, p.goles_local, p.goles_visitante, "
                   + "       (p.goles_local + p.goles_visitante) AS total "
                   + "FROM Partido p "
                   + "JOIN Equipo el ON p.id_equipo_local = el.id "
                   + "JOIN Equipo ev ON p.id_equipo_visitante = ev.id "
                   + "WHERE p.id_torneo = ? AND p.goles_local IS NOT NULL "
                   + "ORDER BY total DESC "
                   + "LIMIT 5";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Object[]{
                        rs.getString(1), rs.getString(2),
                        rs.getInt(3), rs.getInt(4), rs.getInt(5)
                    });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
    
    
    
}