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
        String sql = "SELECT t.id, t.id_partido, t.id_jugador, t.tipo, t.minuto, "
                   + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador "
                   + "FROM Tarjeta t "
                   + "JOIN Jugador j ON t.id_jugador = j.id "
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
        String sql = "SELECT t.id, t.id_partido, t.id_jugador, t.tipo, t.minuto, "
                   + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador "
                   + "FROM Tarjeta t "
                   + "JOIN Jugador  j ON t.id_jugador  = j.id "
                   + "JOIN Equipo   e ON j.id_equipo   = e.id "
                   + "JOIN Grupo    g ON e.id_grupo     = g.id "
                   + "WHERE g.id_torneo = ? "
                   + "ORDER BY t.tipo DESC, j.apellido";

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
        String sql = "INSERT INTO Tarjeta (id_partido, id_jugador, tipo, minuto) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt   (1, t.getIdPartido());
            ps.setInt   (2, t.getIdJugador());
            ps.setString(3, t.getTipo());
            ps.setInt   (4, t.getMinuto());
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
        t.setTipo         (rs.getString("tipo"));
        t.setMinuto       (rs.getInt   ("minuto"));
        t.setNombreJugador(rs.getString("nombre_jugador"));
        return t;
    }
}