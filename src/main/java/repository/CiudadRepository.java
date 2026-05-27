package repository;

import model.Ciudad;
import util.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CiudadRepository {

	public Ciudad buscarPorNombre(String nombre) {
		String sql = "SELECT id, nombre_ciudad FROM Ciudad WHERE nombre_ciudad = ?";
		try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nombre);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next())
					return mapear(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public Ciudad insertar(String nombreCiudad) {
		String sql = "INSERT INTO Ciudad (nombre_ciudad) VALUES (?)";
		try (Connection con = Conexion.obtener();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, nombreCiudad);
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next())
					return new Ciudad(rs.getInt(1), nombreCiudad);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	public List<Ciudad> listarTodas() {
		List<Ciudad> lista = new ArrayList<>();
		String sql = "SELECT id, nombre_ciudad FROM Ciudad ORDER BY nombre_ciudad";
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

	private Ciudad mapear(ResultSet rs) throws SQLException {
		return new Ciudad(rs.getInt("id"), rs.getString("nombre_ciudad"));
	}
}
