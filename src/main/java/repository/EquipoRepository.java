package repository;

import model.Equipo;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoRepository {

	// ── Listar equipos de un grupo ────────────────────────────
	public List<Equipo> listarPorGrupo(int idGrupo) {
		List<Equipo> lista = new ArrayList<>();
		String sql = "SELECT e.id, e.nombre, e.id_ciudad, c.nombre_ciudad, e.id_grupo, e.id_estado, er.estado_registro "
				+ "FROM Equipo e "
				+ "JOIN Ciudad c ON e.id_ciudad = c.id "
				+ "JOIN EstadoRegistro er ON e.id_estado = er.id "
				+ "WHERE e.id_grupo = ? ORDER BY e.nombre";

		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, idGrupo);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					lista.add(mapearSimple(rs)); // ← cambio
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	public List<Equipo> listarPorTorneo(int idTorneo) {
		List<Equipo> lista = new ArrayList<>();
		String sql = "SELECT e.id, e.nombre, e.id_ciudad, c.nombre_ciudad, e.id_grupo, e.id_estado, er.estado_registro, g.nombre AS nombre_grupo "
				+ "FROM Equipo e "
				+ "JOIN Ciudad c ON e.id_ciudad = c.id "
				+ "JOIN EstadoRegistro er ON e.id_estado = er.id "
				+ "JOIN Grupo g ON e.id_grupo = g.id "
				+ "WHERE g.id_torneo = ? ORDER BY g.nombre, e.nombre";

		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, idTorneo);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					lista.add(mapearConGrupo(rs)); // ← cambio
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	// Para consultas SIN JOIN de grupo (buscarPorId, listarPorGrupo)
	private Equipo mapearSimple(ResultSet rs) throws SQLException {
		return new Equipo(
				rs.getInt("id"),
				rs.getString("nombre"),
				rs.getInt("id_ciudad"),
				rs.getString("nombre_ciudad"),
				rs.getInt("id_grupo"),
				rs.getInt("id_estado"),
				rs.getString("estado_registro")
		);
	}

	// Para consultas CON JOIN de grupo (listarPorTorneo)
	private Equipo mapearConGrupo(ResultSet rs) throws SQLException {
		Equipo e = mapearSimple(rs);
		e.setNombreGrupo(rs.getString("nombre_grupo"));
		return e;
	}

	/*
	 * // ── Listar equipos de un torneo (para partidos) ─────────── public
	 * List<Equipo> listarPorTorneo(int idTorneo) { List<Equipo> lista = new
	 * ArrayList<>(); String sql =
	 * "SELECT e.id, e.nombre, e.ciudad, e.id_grupo, e.activo " + "FROM Equipo e " +
	 * "JOIN Grupo g ON e.id_grupo = g.id " +
	 * "WHERE g.id_torneo = ? AND e.activo = 1 ORDER BY e.nombre";
	 * 
	 * try (Connection con = Conexion.obtener(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setInt(1, idTorneo); try (ResultSet rs = ps.executeQuery()) { while
	 * (rs.next()) lista.add(mapear(rs)); } } catch (SQLException e) {
	 * e.printStackTrace(); } return lista; }
	 */
	// ── Buscar por ID ─────────────────────────────────────────
	public Equipo buscarPorId(int id) {
		String sql = "SELECT e.id, e.nombre, e.id_ciudad, c.nombre_ciudad, e.id_grupo, e.id_estado, er.estado_registro "
				+ "FROM Equipo e "
				+ "JOIN Ciudad c ON e.id_ciudad = c.id "
				+ "JOIN EstadoRegistro er ON e.id_estado = er.id "
				+ "WHERE e.id = ?";

		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next())
					return mapearSimple(rs); // ← cambio
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	// ── Insertar ──────────────────────────────────────────────
	public boolean insertar(Equipo e) {
		// MIGRADO: ciudad String → id_ciudad INT
		String sql = "INSERT INTO Equipo (nombre, id_ciudad, id_grupo) VALUES (?, ?, ?)";

		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, e.getNombre());
			ps.setInt(2, e.getIdCiudad());
			ps.setInt(3, e.getIdGrupo());
			return ps.executeUpdate() > 0;

		} catch (SQLException e2) {
			e2.printStackTrace();
			return false;
		}
	}

	// ── Marcar como inactivo (Regla 12) ──────────────────────
	public boolean desactivar(int id) {
		// MIGRADO: activo = 0 → id_estado = 2
		String sql = "UPDATE Equipo SET id_estado = 2 WHERE id = ?";

		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			return ps.executeUpdate() > 0;

		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean existeEnTorneo(String nombre, int idTorneo) {
	    String sql = "SELECT COUNT(*) FROM Equipo e "
	               + "JOIN Grupo g ON e.id_grupo = g.id "
	               + "WHERE e.nombre = ? AND g.id_torneo = ?";
	    try (Connection con = Conexion.obtener();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setString(1, nombre);
	        ps.setInt   (2, idTorneo);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return false;
	}

	public boolean reactivar(int id) {
		// MIGRADO: activo = 1 → id_estado = 1
	    String sql = "UPDATE Equipo SET id_estado = 1 WHERE id = ?";
	    try (Connection con = Conexion.obtener();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setInt(1, id);
	        return ps.executeUpdate() > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}


	/*
	 * // ── Mapear ResultSet → Equipo ───────────────────────────── private Equipo
	 * mapear(ResultSet rs) throws SQLException { return new Equipo( rs.getInt
	 * ("id"), rs.getString ("nombre"), rs.getString ("ciudad"), rs.getInt
	 * ("id_grupo"), rs.getBoolean("activo") ); }
	 */
}