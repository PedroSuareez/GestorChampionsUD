package repository;

import model.Torneo;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TorneoRepository {

    public List<Torneo> listarTodos() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, anio, estado, cantidad_equipos_por_grupo, formato_eliminatoria FROM Torneo ORDER BY anio DESC";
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

    public Torneo buscarPorId(int id) {
    	String sql = "SELECT id, nombre, anio, estado, cantidad_equipos_por_grupo, formato_eliminatoria FROM Torneo WHERE id = ?";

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
    	String sql = "INSERT INTO Torneo (nombre, anio, estado, cantidad_equipos_por_grupo, formato_eliminatoria) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, t.getNombre());
            ps.setInt(2, t.getAnio());
            ps.setString(3, t.getEstado());
            ps.setObject(4, t.getCantidadEquiposPorGrupo());
            ps.setString(5, t.getFormatoEliminatoria() != null ? t.getFormatoEliminatoria() : "CLASICO");
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cambiarEstado(int id, String nuevoEstado) {
        String sql = "UPDATE Torneo SET estado = ? WHERE id = ?";

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Torneo mapear(ResultSet rs) throws SQLException {
        Torneo t = new Torneo(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getInt("anio"),
            rs.getString("estado")
        );
        t.setCantidadEquiposPorGrupo((Integer) rs.getObject("cantidad_equipos_por_grupo"));
        t.setFormatoEliminatoria(rs.getString("formato_eliminatoria"));
        return t;
    }
    public boolean actualizarFormato(int id, String formato) {
        String sql = "UPDATE Torneo SET formato_eliminatoria = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, formato);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}