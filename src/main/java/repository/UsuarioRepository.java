package repository;

import model.RolUsuario;
import model.Usuario;
import util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository {

	// ── Login ─────────────────────────────────────────────────
	public Usuario login(String nombre, String password) {
		String sql = "SELECT u.id, u.nombre, r.id AS id_rol, r.rol " + "FROM Usuario u "
				+ "JOIN RolUsuario r ON u.id_rol = r.id " + "WHERE u.nombre = ? AND u.password_hash = SHA2(?, 256)";
		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nombre);
			ps.setString(2, password);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next())
					return mapear(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	// ── Listar todos ──────────────────────────────────────────
	public List<Usuario> listarTodos() {
		List<Usuario> lista = new ArrayList<>();
		String sql = "SELECT u.id, u.nombre, r.id AS id_rol, r.rol " + "FROM Usuario u "
				+ "JOIN RolUsuario r ON u.id_rol = r.id " + "ORDER BY r.rol, u.nombre";
		try (Connection con = Conexion.obtener();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next())
				lista.add(mapear(rs));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	// ── Listar roles (para el combo del form) ─────────────────
	public List<RolUsuario> listarRoles() {
		List<RolUsuario> lista = new ArrayList<>();
		String sql = "SELECT id, rol FROM RolUsuario ORDER BY id";
		try (Connection con = Conexion.obtener();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next())
				lista.add(new RolUsuario(rs.getInt("id"), rs.getString("rol")));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return lista;
	}

	// ── Insertar ──────────────────────────────────────────────
	public boolean insertar(String nombre, String password, int idRol) {
		String sql = "INSERT INTO Usuario (nombre, password_hash, id_rol) " + "VALUES (?, SHA2(?, 256), ?)";
		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nombre);
			ps.setString(2, password);
			ps.setInt(3, idRol);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// ── Eliminar ──────────────────────────────────────────────
	public boolean eliminar(int id) {
		String sql = "DELETE FROM Usuario WHERE id = ?";
		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	// ── Mapper ────────────────────────────────────────────────
	private Usuario mapear(ResultSet rs) throws SQLException {
		RolUsuario rol = new RolUsuario(rs.getInt("id_rol"), rs.getString("rol"));
		return new Usuario(rs.getInt("id"), rs.getString("nombre"), rol);
	}
}