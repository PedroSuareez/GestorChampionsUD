package repository;

import util.Conexion;
import java.sql.*;
import java.util.*;

public class EjecutorConsulta {

    public Map<String, Object> ejecutar(String sql) {
        Map<String, Object> resultado = new LinkedHashMap<>();
        List<String> columnas = new ArrayList<>();
        List<List<String>> filas = new ArrayList<>();
        String error = null;

        // Seguridad: solo SELECT
        String sqlLimpio = sql.trim().toUpperCase();
        if (!sqlLimpio.startsWith("SELECT") && !sqlLimpio.startsWith("WITH")) {
            resultado.put("error", "Solo se permiten consultas SELECT.");
            resultado.put("columnas", columnas);
            resultado.put("filas", filas);
            return resultado;
        }

        try (Connection con = Conexion.obtener();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            for (int i = 1; i <= cols; i++) {
                columnas.add(meta.getColumnLabel(i));
            }
            while (rs.next()) {
                List<String> fila = new ArrayList<>();
                for (int i = 1; i <= cols; i++) {
                    Object val = rs.getObject(i);
                    fila.add(val != null ? val.toString() : "");
                }
                filas.add(fila);
            }

        } catch (SQLException e) {
            error = "Error SQL: " + e.getMessage();
            System.err.println("=== ERROR EJECUTOR ===\n" + e.getMessage());
        }

        resultado.put("columnas", columnas);
        resultado.put("filas", filas);
        resultado.put("error", error);
        return resultado;
    }
}