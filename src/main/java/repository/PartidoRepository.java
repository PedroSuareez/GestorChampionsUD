package repository;

import model.Partido;
import util.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PartidoRepository {

    // ── Listar partidos de un torneo por fase ─────────────────────────────────
    // Usa LEFT JOIN con subqueries agrupadas en lugar de subconsultas correlacionadas.
    // La clave del fix está en "cnt": si no hay ninguna fila en Gol para el partido,
    // cnt.total_goles es NULL → CASE devuelve NULL → tieneResultado() = false.
    // Si cnt existe (hay al menos un gol), COALESCE(n, 0) devuelve 0 o más → correcto.
    public List<Partido> listarPorTorneoYFase(int idTorneo, String fase) {
        List<Partido> lista = new ArrayList<>();

        String sql =
            "SELECT "
          + "    p.id, p.fecha, fp.fase AS fase, p.id_fase, p.id_torneo, "
          + "    ppL.id_equipo  AS id_equipo_local, "
          + "    ppV.id_equipo  AS id_equipo_visitante, "
          + "    eq_l.nombre    AS nombre_local, "
          + "    eq_v.nombre    AS nombre_visitante, "
          + "    g_l.nombre     AS grupo_local, "
          + "    g_v.nombre     AS grupo_visitante, "
          // Si cnt es NULL → partido sin ningún gol → NULL (Pendiente en UI)
          // Si cnt existe  → COALESCE(n, 0) puede ser 0 en un 0-0 real
          + "    CASE WHEN cnt.total_goles IS NULL THEN NULL "
          + "         ELSE COALESCE(goles_l.n, 0) "
          + "    END AS goles_local, "
          + "    CASE WHEN cnt.total_goles IS NULL THEN NULL "
          + "         ELSE COALESCE(goles_v.n, 0) "
          + "    END AS goles_visitante "
          + "FROM Partido p "
          + "JOIN FasePartido fp ON p.id_fase = fp.id "
          + "JOIN ParticipacionPartido ppL ON ppL.id_partido = p.id AND ppL.id_rol = 1 "
          + "JOIN ParticipacionPartido ppV ON ppV.id_partido = p.id AND ppV.id_rol = 2 "
          + "JOIN Equipo eq_l ON eq_l.id = ppL.id_equipo "
          + "JOIN Equipo eq_v ON eq_v.id = ppV.id_equipo "
          + "JOIN Grupo  g_l  ON g_l.id  = eq_l.id_grupo "
          + "JOIN Grupo  g_v  ON g_v.id  = eq_v.id_grupo "
          // ¿Existe al menos un gol en este partido? → NULL si no hay ninguno
          + "LEFT JOIN ( "
          + "    SELECT id_partido, COUNT(*) AS total_goles "
          + "    FROM Gol GROUP BY id_partido "
          + ") cnt ON cnt.id_partido = p.id "
          // Goles del equipo local
          + "LEFT JOIN ( "
          + "    SELECT g.id_partido, COUNT(*) AS n "
          + "    FROM Gol g "
          + "    JOIN Jugador j ON g.id_jugador = j.id "
          + "    JOIN ParticipacionPartido pe ON pe.id_partido = g.id_partido AND pe.id_rol = 1 "
          + "    WHERE j.id_equipo = pe.id_equipo "
          + "    GROUP BY g.id_partido "
          + ") goles_l ON goles_l.id_partido = p.id "
          // Goles del equipo visitante
          + "LEFT JOIN ( "
          + "    SELECT g.id_partido, COUNT(*) AS n "
          + "    FROM Gol g "
          + "    JOIN Jugador j ON g.id_jugador = j.id "
          + "    JOIN ParticipacionPartido pe ON pe.id_partido = g.id_partido AND pe.id_rol = 2 "
          + "    WHERE j.id_equipo = pe.id_equipo "
          + "    GROUP BY g.id_partido "
          + ") goles_v ON goles_v.id_partido = p.id "
          + "WHERE p.id_torneo = ? AND fp.fase = ? "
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

    // ── Buscar por ID ─────────────────────────────────────────────────────────
    public Partido buscarPorId(int id) {
        String sql =
            "SELECT p.id, p.fecha, fp.fase AS fase, p.id_torneo, p.id_fase, "
          + "       ppL.id_equipo AS id_equipo_local, "
          + "       ppV.id_equipo AS id_equipo_visitante, "
          + "       el.nombre    AS nombre_local, "
          + "       ev.nombre    AS nombre_visitante, "
          + "       CASE WHEN EXISTS (SELECT 1 FROM Gol WHERE id_partido = p.id) "
          + "            THEN (SELECT COUNT(*) FROM Gol g "
          + "                  JOIN Jugador j ON g.id_jugador = j.id "
          + "                  WHERE g.id_partido = p.id "
          + "                    AND j.id_equipo = ppL.id_equipo) "
          + "            ELSE NULL END AS goles_local, "
          + "       CASE WHEN EXISTS (SELECT 1 FROM Gol WHERE id_partido = p.id) "
          + "            THEN (SELECT COUNT(*) FROM Gol g "
          + "                  JOIN Jugador j ON g.id_jugador = j.id "
          + "                  WHERE g.id_partido = p.id "
          + "                    AND j.id_equipo = ppV.id_equipo) "
          + "            ELSE NULL END AS goles_visitante "
          + "FROM Partido p "
          + "JOIN FasePartido fp             ON p.id_fase      = fp.id "
          + "JOIN ParticipacionPartido ppL   ON ppL.id_partido = p.id AND ppL.id_rol = 1 "
          + "JOIN ParticipacionPartido ppV   ON ppV.id_partido = p.id AND ppV.id_rol = 2 "
          + "JOIN Equipo el ON ppL.id_equipo = el.id "
          + "JOIN Equipo ev ON ppV.id_equipo = ev.id "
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

    // ── Insertar partido ──────────────────────────────────────────────────────
    // Inserta en Partido y luego dos filas en ParticipacionPartido (LOCAL / VISITANTE)
    public boolean insertar(Partido p) {
        String sqlPartido = "INSERT INTO Partido (fecha, id_fase, id_torneo) VALUES (?, ?, ?)";
        String sqlPart    = "INSERT INTO ParticipacionPartido (id_partido, id_equipo, id_rol, clasificado) "
                          + "VALUES (?, ?, ?, 0)";

        Connection con = null;
        try {
            con = Conexion.obtener();
            con.setAutoCommit(false);

            int idPartido;
            try (PreparedStatement ps = con.prepareStatement(sqlPartido, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(p.getFecha()));
                ps.setInt (2, p.getIdFase());
                ps.setInt (3, p.getIdTorneo());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    idPartido = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlPart)) {
                // LOCAL
                ps.setInt(1, idPartido);
                ps.setInt(2, p.getIdEquipoLocal());
                ps.setInt(3, 1);
                ps.executeUpdate();
                // VISITANTE
                ps.setInt(1, idPartido);
                ps.setInt(2, p.getIdEquipoVisitante());
                ps.setInt(3, 2);
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (SQLException ignored) {}
            return false;
        } finally {
            try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException ignored) {}
        }
    }

    // ── Calcular marcador desde tabla Gol ─────────────────────────────────────
    public int[] calcularMarcador(int idPartido) {
        String sql =
            "SELECT "
          + "  SUM(CASE WHEN j.id_equipo = ppL.id_equipo THEN 1 ELSE 0 END) AS goles_local, "
          + "  SUM(CASE WHEN j.id_equipo = ppV.id_equipo THEN 1 ELSE 0 END) AS goles_visitante "
          + "FROM Gol g "
          + "JOIN Jugador j ON g.id_jugador = j.id "
          + "JOIN ParticipacionPartido ppL ON ppL.id_partido = g.id_partido AND ppL.id_rol = 1 "
          + "JOIN ParticipacionPartido ppV ON ppV.id_partido = g.id_partido AND ppV.id_rol = 2 "
          + "WHERE g.id_partido = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new int[]{ rs.getInt("goles_local"), rs.getInt("goles_visitante") };
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new int[]{0, 0};
    }

    // ── ¿Todos los partidos de grupos tienen resultado? (Regla 10) ────────────
    // Un partido "tiene resultado" si existe al menos una fila en Gol para él.
    // Caso especial 0-0: un partido que termina 0-0 real NUNCA tendrá filas en Gol,
    // por lo que es indistinguible de uno sin jugar. Si tu dominio requiere distinguirlo,
    // necesitarías una columna booleana "resultado_registrado" en Partido.
    public boolean todosConResultado(int idTorneo) {
        String sql =
            "SELECT COUNT(*) FROM Partido p "
          + "JOIN FasePartido fp ON p.id_fase = fp.id "
          + "WHERE p.id_torneo = ? AND fp.fase = 'GRUPOS' "
          + "AND p.id NOT IN (SELECT DISTINCT id_partido FROM Gol)";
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

    // ── ¿Ya existe ese partido? (Regla 4) ────────────────────────────────────
    public boolean existePartido(int idEquipoLocal, int idEquipoVisitante,
                                  int idTorneo, String fase) {
        String sql =
            "SELECT COUNT(*) FROM ParticipacionPartido pp1 "
          + "JOIN ParticipacionPartido pp2 ON pp1.id_partido = pp2.id_partido "
          + "JOIN Partido p     ON pp1.id_partido = p.id "
          + "JOIN FasePartido fp ON p.id_fase      = fp.id "
          + "WHERE ((pp1.id_equipo = ? AND pp2.id_equipo = ?) "
          + "    OR (pp1.id_equipo = ? AND pp2.id_equipo = ?)) "
          + "AND p.id_torneo = ? AND fp.fase = ?";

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

    // ── Actualizar fecha de un partido ────────────────────────────────────────
    public boolean actualizarFecha(int idPartido, LocalDate fecha) {
        String sql = "UPDATE Partido SET fecha = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt (2, idPartido);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Fecha del último partido de grupos ────────────────────────────────────
    public LocalDate fechaUltimoPartidoGrupos(int idTorneo) {
        String sql =
            "SELECT MAX(p.fecha) FROM Partido p "
          + "JOIN FasePartido fp ON p.id_fase = fp.id "
          + "WHERE p.id_torneo = ? AND fp.fase = 'GRUPOS'";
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

    // ── Fecha del último partido de una fase ──────────────────────────────────
    public LocalDate fechaUltimoPartidoPorFase(int idTorneo, String fase) {
        String sql =
            "SELECT MAX(p.fecha) FROM Partido p "
          + "JOIN FasePartido fp ON p.id_fase = fp.id "
          + "WHERE p.id_torneo = ? AND fp.fase = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getDate(1) != null)
                    return rs.getDate(1).toLocalDate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Listar partidos CON resultado de una fase ─────────────────────────────
    // Solo devuelve partidos que tengan al menos un gol registrado.
    public List<Partido> listarConResultadoPorFase(int idTorneo, String fase) {
        List<Partido> lista = new ArrayList<>();
        String sql =
            "SELECT p.id, p.fecha, fp.fase AS fase, p.id_torneo, p.id_fase, "
          + "       ppL.id_equipo AS id_equipo_local, "
          + "       ppV.id_equipo AS id_equipo_visitante, "
          + "       el.nombre    AS nombre_local, "
          + "       ev.nombre    AS nombre_visitante, "
          // Aquí sí existe al menos un gol (filtrado por AND EXISTS abajo),
          // así que el CASE siempre entrará por la rama THEN → nunca NULL.
          + "       (SELECT COUNT(*) FROM Gol g "
          + "        JOIN Jugador j ON g.id_jugador = j.id "
          + "        WHERE g.id_partido = p.id "
          + "          AND j.id_equipo = ppL.id_equipo) AS goles_local, "
          + "       (SELECT COUNT(*) FROM Gol g "
          + "        JOIN Jugador j ON g.id_jugador = j.id "
          + "        WHERE g.id_partido = p.id "
          + "          AND j.id_equipo = ppV.id_equipo) AS goles_visitante "
          + "FROM Partido p "
          + "JOIN FasePartido fp             ON p.id_fase      = fp.id "
          + "JOIN ParticipacionPartido ppL   ON ppL.id_partido = p.id AND ppL.id_rol = 1 "
          + "JOIN ParticipacionPartido ppV   ON ppV.id_partido = p.id AND ppV.id_rol = 2 "
          + "JOIN Equipo el ON ppL.id_equipo = el.id "
          + "JOIN Equipo ev ON ppV.id_equipo = ev.id "
          + "WHERE p.id_torneo = ? AND fp.fase = ? "
          + "AND EXISTS (SELECT 1 FROM Gol WHERE id_partido = p.id) "
          + "ORDER BY p.id";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // ── Contar partidos de una fase ───────────────────────────────────────────
    public int contarPartidosPorFase(int idTorneo, String fase) {
        String sql =
            "SELECT COUNT(*) FROM Partido p "
          + "JOIN FasePartido fp ON p.id_fase = fp.id "
          + "WHERE p.id_torneo = ? AND fp.fase = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, idTorneo);
            ps.setString(2, fase);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── Top 5 partidos con más goles ──────────────────────────────────────────
    public List<Object[]> partidosConMasGoles(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        String sql =
            "SELECT el.nombre, ev.nombre, "
          + "  (SELECT COUNT(*) FROM Gol g JOIN Jugador j ON g.id_jugador = j.id "
          + "   WHERE g.id_partido = p.id AND j.id_equipo = ppL.id_equipo) AS goles_local, "
          + "  (SELECT COUNT(*) FROM Gol g JOIN Jugador j ON g.id_jugador = j.id "
          + "   WHERE g.id_partido = p.id AND j.id_equipo = ppV.id_equipo) AS goles_visitante, "
          + "  (SELECT COUNT(*) FROM Gol WHERE id_partido = p.id) AS total "
          + "FROM Partido p "
          + "JOIN ParticipacionPartido ppL ON ppL.id_partido = p.id AND ppL.id_rol = 1 "
          + "JOIN ParticipacionPartido ppV ON ppV.id_partido = p.id AND ppV.id_rol = 2 "
          + "JOIN Equipo el ON ppL.id_equipo = el.id "
          + "JOIN Equipo ev ON ppV.id_equipo = ev.id "
          + "WHERE p.id_torneo = ? "
          + "AND EXISTS (SELECT 1 FROM Gol WHERE id_partido = p.id) "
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

    // ── Mapear ResultSet → Partido (sin grupos) ───────────────────────────────
    // CRÍTICO: usa getObject() para preservar NULL de goles_local/goles_visitante.
    // Si se usara getInt(), Java convierte NULL → 0 y tieneResultado() daría true
    // para partidos sin goles (el bug original).
    private Partido mapear(ResultSet rs) throws SQLException {
        Partido p = new Partido();
        p.setId               (rs.getInt   ("id"));
        p.setIdFase           (rs.getInt   ("id_fase"));
        p.setFase             (rs.getString("fase"));
        p.setIdTorneo         (rs.getInt   ("id_torneo"));
        p.setFecha            (rs.getDate  ("fecha").toLocalDate());
        p.setIdEquipoLocal    (rs.getInt   ("id_equipo_local"));
        p.setIdEquipoVisitante(rs.getInt   ("id_equipo_visitante"));
        p.setNombreEquipoLocal    (rs.getString("nombre_local"));
        p.setNombreEquipoVisitante(rs.getString("nombre_visitante"));

        // getObject() preserva NULL → null en Java
        // getInt()    convierte NULL → 0  (causa el bug de "0 — 0 en todos")
        Object gl = rs.getObject("goles_local");
        p.setGolesLocal(gl != null ? ((Number) gl).intValue() : null);

        Object gv = rs.getObject("goles_visitante");
        p.setGolesVisitante(gv != null ? ((Number) gv).intValue() : null);

        return p;
    }

    // ── Mapear ResultSet → Partido (con grupos) ───────────────────────────────
    private Partido mapearConGrupos(ResultSet rs) throws SQLException {
        Partido p = mapear(rs);
        p.setNombreGrupoLocal    (rs.getString("grupo_local"));
        p.setNombreGrupoVisitante(rs.getString("grupo_visitante"));
        return p;
    }
    
    
 // ── Contar partidos jugados (con al menos un gol) ─────────────
    public int contarJugados(int idTorneo) {
        String sql = "SELECT COUNT(DISTINCT id_partido) FROM Gol g "
                   + "JOIN Partido p ON g.id_partido = p.id "
                   + "WHERE p.id_torneo = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── Contar total de partidos del torneo ───────────────────────
    public int contarTotalPorTorneo(int idTorneo) {
        String sql = "SELECT COUNT(*) FROM Partido WHERE id_torneo = ?";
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