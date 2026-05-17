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
                   + "       CONCAT(j.nombre, ' ', j.apellido) AS nombre_jugador "
                   + "FROM Gol g "
                   + "JOIN Jugador j ON g.id_jugador = j.id "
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
        return g;
    }
}