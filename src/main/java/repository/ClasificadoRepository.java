package repository;

import model.TablaPosiciones;
import util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasificadoRepository {

    public List<TablaPosiciones> tablaPorTorneo(int idTorneo) {
        List<TablaPosiciones> lista = new ArrayList<>();
        String sql = "SELECT * FROM v_tabla_posiciones WHERE id_torneo = ?";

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

    private TablaPosiciones mapear(ResultSet rs) throws SQLException {
        TablaPosiciones t = new TablaPosiciones();
        t.setIdTorneo (rs.getInt   ("id_torneo"));
        t.setIdGrupo  (rs.getInt   ("id_grupo"));
        t.setGrupo    (rs.getString("grupo"));
        t.setIdEquipo (rs.getInt   ("id_equipo"));
        t.setEquipo   (rs.getString("equipo"));
        t.setPj       (rs.getInt   ("PJ"));
        t.setG        (rs.getInt   ("G"));
        t.setE        (rs.getInt   ("E"));
        t.setP        (rs.getInt   ("P"));
        t.setGf       (rs.getInt   ("GF"));
        t.setGc       (rs.getInt   ("GC"));
        t.setDg       (rs.getInt   ("DG"));
        t.setPts      (rs.getInt   ("Pts"));
        return t;
    }
}