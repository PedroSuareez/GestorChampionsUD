package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import repository.ConsultasPredeterminadas;
import repository.EjecutorConsulta;
import service.SQLGenerator;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named
@SessionScoped
public class ConsolaBean implements Serializable {

	private String pregunta;
	private String sqlGenerado;
	private List<String> columnas;
	private List<List<String>> filas;
	private String mensajeError;
	private boolean consultaEjecutada = false;
	private boolean mostrarSQL = false;

	private final ConsultasPredeterminadas consultasPred = new ConsultasPredeterminadas();
	private final SQLGenerator generator = new SQLGenerator();
	private final EjecutorConsulta ejecutor = new EjecutorConsulta();

	public void consultar() {
		mensajeError = null;
		sqlGenerado = null;
		columnas = null;
		filas = null;
		consultaEjecutada = false;
		mostrarSQL = false;

		if (pregunta == null || pregunta.trim().isEmpty()) {
			mensajeError = "Escribe una pregunta.";
			return;
		}

		sqlGenerado = generator.generarSQL(pregunta.trim());

		if (sqlGenerado == null || sqlGenerado.startsWith("ERROR")) {
			mensajeError = "Error, el Programa no permite eso.";
			sqlGenerado = null;
			return;
		}

		Map<String, Object> resultado = ejecutor.ejecutar(sqlGenerado);
		columnas = (List<String>) resultado.get("columnas");
		filas = (List<List<String>>) resultado.get("filas");
		String err = (String) resultado.get("error");

		if (err != null) {
			mensajeError = err;
			columnas = null;
			filas = null;
		} else {
			consultasPred.registrar(pregunta.trim(), sqlGenerado);
			consultaEjecutada = true;
			if (filas.isEmpty()) {
				mensajeError = "en la base de datos no hay resultados para esa consulta.";
			}
		}
	}

	public void limpiar() {
		pregunta = null;
		sqlGenerado = null;
		columnas = null;
		filas = null;
		mensajeError = null;
		consultaEjecutada = false;
		mostrarSQL = false;
	}

	public void verSQL() {
		mostrarSQL = true;
	}
	
	public void ocultarSQL() {
	    mostrarSQL = false;
	}

	// ── Getters y Setters ─────────────────────────────────────
	public String getPregunta() {
		return pregunta;
	}

	public void setPregunta(String p) {
		this.pregunta = p;
	}

	public String getSqlGenerado() {
		return sqlGenerado;
	}

	public List<String> getColumnas() {
		return columnas;
	}

	public List<List<String>> getFilas() {
		return filas;
	}

	public String getMensajeError() {
		return mensajeError;
	}

	public boolean isConsultaEjecutada() {
		return consultaEjecutada;
	}

	public boolean isMostrarSQL() {
		return mostrarSQL;
	}

	public void setMostrarSQL(boolean v) {
		this.mostrarSQL = v;
	}
}