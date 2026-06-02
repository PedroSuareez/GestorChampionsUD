package repository;

import model.Tarjeta;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarjetaRepository {

    // ── Listar tarjetas de un partido ─────────────────────────
    public List<Tarjeta> listarPorPartido(int idPartido) {
        List<Tarjeta> lista = new ArrayList<>();
        String sql = "SELECT t.id, t.id_partido, t.id_jugador, t.id_tipo, tt.tipo_tarjeta, t.minuto, "
                + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador, "
                + "       e.nombre AS nombre_equipo " // ← NUEVO
                + "FROM Tarjeta t "
                + "JOIN TipoTarjeta tt ON t.id_tipo = tt.id "
                + "JOIN Jugador j ON t.id_jugador = j.id "
                + "JOIN Equipo e ON j.id_equipo = e.id " // ← NUEVO
                + "WHERE t.id_partido = ? "
                + "ORDER BY t.minuto";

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

    // ── Estadísticas de disciplina (usa la vista) ─────────────
    public List<Tarjeta> disciplinaPorTorneo(int idTorneo) {
        List<Tarjeta> lista = new ArrayList<>();
        String sql = "SELECT t.id, t.id_partido, t.id_jugador, t.id_tipo, tt.tipo_tarjeta, t.minuto, "
                   + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador "
                   + "FROM Tarjeta t "
                   + "JOIN TipoTarjeta tt ON t.id_tipo = tt.id "
                   + "JOIN Jugador  j ON t.id_jugador  = j.id "
                   + "JOIN Equipo   e ON j.id_equipo   = e.id "
                   + "JOIN Grupo    g ON e.id_grupo     = g.id "
                   + "WHERE g.id_torneo = ? "
                   + "ORDER BY tt.tipo_tarjeta DESC, j.apellido";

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

    // ── Insertar tarjeta (Regla 5 — validada en Service) ──────
    public boolean insertar(Tarjeta t) {
        // MIGRADO: tipo String → id_tipo INT
        String sql = "INSERT INTO Tarjeta (id_partido, id_jugador, id_tipo, minuto) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, t.getIdPartido());
            ps.setInt(2, t.getIdJugador());
            ps.setInt(3, t.getIdTipo());
            ps.setInt(4, t.getMinuto());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Mapear ResultSet → Tarjeta ────────────────────────────
    private Tarjeta mapear(ResultSet rs) throws SQLException {
        Tarjeta t = new Tarjeta();
        t.setId           (rs.getInt   ("id"));
        t.setIdPartido    (rs.getInt   ("id_partido"));
        t.setIdJugador    (rs.getInt   ("id_jugador"));
        t.setIdTipo       (rs.getInt   ("id_tipo"));
        t.setTipoTarjeta  (rs.getString("tipo_tarjeta"));
        t.setMinuto       (rs.getInt   ("minuto"));
        t.setNombreJugador(rs.getString("nombre_jugador"));
        try {
            t.setNombreEquipo(rs.getString("nombre_equipo")); // ← NUEVO
        } catch (SQLException ignored) {}
        return t;
    }

    public List<Tarjeta> disciplinaPorTorneoFiltrada(int idTorneo) {
        List<Tarjeta> lista = new ArrayList<>();
        String sql = "SELECT t.id, t.id_partido, t.id_jugador, t.id_tipo, "
                   + "       tt.tipo_tarjeta, t.minuto, "
                   + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador, "
                   + "       e.nombre AS nombre_equipo, "
                   + "       el.nombre AS nombre_equipo_local, "
                   + "       ev.nombre AS nombre_equipo_visitante, "
                   + "       DATE_FORMAT(p.fecha, '%d/%m/%Y') AS fecha_partido "
                   + "FROM Tarjeta t "
                   + "JOIN TipoTarjeta tt ON t.id_tipo    = tt.id "
                   + "JOIN Jugador     j  ON t.id_jugador = j.id "
                   + "JOIN Equipo      e  ON j.id_equipo  = e.id "
                   + "JOIN Grupo       g  ON e.id_grupo   = g.id "
                   + "JOIN Partido     p  ON t.id_partido = p.id "
                   + "JOIN ParticipacionPartido pp_l "
                   + "     ON pp_l.id_partido = p.id AND pp_l.id_rol = 1 "
                   + "JOIN ParticipacionPartido pp_v "
                   + "     ON pp_v.id_partido = p.id AND pp_v.id_rol = 2 "
                   + "JOIN Equipo el ON pp_l.id_equipo = el.id "
                   + "JOIN Equipo ev ON pp_v.id_equipo = ev.id "
                   + "WHERE g.id_torneo = ? "
                   + "ORDER BY tt.tipo_tarjeta DESC, j.apellido ASC";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tarjeta t = mapear(rs);
                    t.setNombreEquipoLocal    (rs.getString("nombre_equipo_local"));
                    t.setNombreEquipoVisitante(rs.getString("nombre_equipo_visitante"));
                    t.setFechaPartido         (rs.getString("fecha_partido"));
                    lista.add(t);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
    

    public List<Object[]> masAmarillas(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        // MIGRADO: t.tipo = 'Amarilla' → tt.tipo_tarjeta = 'Amarilla'
        String sql = "SELECT CONCAT(j.nombre, ' ', j.apellido), e.nombre, COUNT(*) AS total "
                   + "FROM Tarjeta t "
                   + "JOIN TipoTarjeta tt ON t.id_tipo = tt.id "
                   + "JOIN Jugador j ON t.id_jugador = j.id "
                   + "JOIN Equipo e ON j.id_equipo = e.id "
                   + "JOIN Grupo g ON e.id_grupo = g.id "
                   + "JOIN Partido p ON t.id_partido = p.id "
                   + "WHERE g.id_torneo = ? AND tt.tipo_tarjeta = 'Amarilla' "
                   + "GROUP BY j.id, j.nombre, j.apellido, e.nombre "
                   + "ORDER BY total DESC "
                   + "LIMIT 5";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Object[]> masRojas(int idTorneo) {
        List<Object[]> lista = new ArrayList<>();
        // MIGRADO: t.tipo = 'Roja' → tt.tipo_tarjeta = 'Roja'
        String sql = "SELECT CONCAT(j.nombre, ' ', j.apellido), e.nombre, COUNT(*) AS total "
                   + "FROM Tarjeta t "
                   + "JOIN TipoTarjeta tt ON t.id_tipo = tt.id "
                   + "JOIN Jugador j ON t.id_jugador = j.id "
                   + "JOIN Equipo e ON j.id_equipo = e.id "
                   + "JOIN Grupo g ON e.id_grupo = g.id "
                   + "JOIN Partido p ON t.id_partido = p.id "
                   + "WHERE g.id_torneo = ? AND tt.tipo_tarjeta = 'Roja' "
                   + "GROUP BY j.id, j.nombre, j.apellido, e.nombre "
                   + "ORDER BY total DESC "
                   + "LIMIT 5";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTorneo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}