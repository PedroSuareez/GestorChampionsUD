package service;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class SQLGenerator {

	private static final String API_KEY = "soy gay";
	private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
			+ API_KEY;

	private static final String SCHEMA = """
	        Tablas disponibles en MySQL 8.0 (base de datos: goaltrack_champions_v2):

	        - RolUsuario(id, rol)
	        - Usuario(id, nombre, password_hash, id_rol)
	        - EstadoTorneo(id, estado_torneo)
	        - Posicion(id, posicion)
	        - FasePartido(id, fase)
	        - TipoTarjeta(id, tipo_tarjeta)
	        - EstadoRegistro(id, estado_registro)
	        - RolPartido(id, rol_partido)
	        - Ciudad(id, nombre_ciudad)
	        - Torneo(id, nombre, anio, id_estado, numero_grupos, cantidad_equipos_por_grupo)
	        - Grupo(id, nombre, id_torneo)
	        - Equipo(id, nombre, id_ciudad, id_grupo, id_estado)
	        - Jugador(id, nombre, apellido, numero_camiseta, id_posicion, id_equipo, id_estado)
	        - Partido(id, fecha, id_fase, id_torneo)
	        - ParticipacionPartido(id_partido, id_equipo, id_rol, clasificado)
	        - Gol(id, id_partido, id_jugador, minuto)
	        - Tarjeta(id, id_partido, id_jugador, id_tipo, minuto)

	        Vistas disponibles:
	        - v_tabla_posiciones(id_torneo, id_grupo, grupo, id_equipo, equipo, PJ, G, E, P, GF, GC, DG, Pts)
	        - v_clasificados(id_torneo, torneo, fase, id_equipo, equipo)
	        - v_goleadores(id, nombre, apellido, equipo, goles)
	        - v_disciplina(id, nombre, apellido, equipo, amarillas, rojas)

	        VALORES EXACTOS DE LOS CATÁLOGOS (úsalos tal cual, sin variaciones):
	        - FasePartido.fase: 'GRUPOS', 'OCTAVOS', 'CUARTOS', 'SEMIFINAL', 'FINAL'
	        - TipoTarjeta.tipo_tarjeta: 'Amarilla', 'Roja'
	        - EstadoTorneo.estado_torneo: 'Activo', 'Finalizado'
	        - EstadoRegistro.estado_registro: 'Activo', 'Inactivo'
	        - RolPartido.rol_partido: 'LOCAL', 'VISITANTE'
	        - Posicion.posicion: 'Portero', 'Defensa', 'Mediocampista', 'Delantero'
	        - RolUsuario.rol: 'VIEWER', 'ADMIN', 'SUPERADMIN'

	        RELACIONES CLAVE:
	        - Equipo.id_grupo -> Grupo.id -> Grupo.id_torneo -> Torneo.id
	        - Jugador.id_equipo -> Equipo.id
	        - Jugador.id_posicion -> Posicion.id
	        - Partido.id_fase -> FasePartido.id
	        - Partido.id_torneo -> Torneo.id
	        - ParticipacionPartido.id_partido -> Partido.id
	        - ParticipacionPartido.id_equipo -> Equipo.id
	        - ParticipacionPartido.id_rol -> RolPartido.id
	        - Gol.id_partido -> Partido.id
	        - Gol.id_jugador -> Jugador.id
	        - Tarjeta.id_jugador -> Jugador.id
	        - Tarjeta.id_tipo -> TipoTarjeta.id

	        PREFERENCIAS DE CONSULTA:
	        - Para goleadores, clasificados, posiciones y disciplina usa las VISTAS directamente.
	        - Para filtrar por fase usa JOIN con FasePartido y compara fp.fase con los valores exactos.
	        - El marcador de un partido se obtiene contando goles desde la tabla Gol JOIN Jugador.
	        - v_clasificados.fase indica la fase EN QUE clasificaron, no la fase a la que avanzan.
	          Ej: ganador de OCTAVOS aparece con fase = 'OCTAVOS', no 'CUARTOS'.

	        CONSULTAS COMPLEJAS — PATRONES RECOMENDADOS:
	        - Para encontrar la fase más avanzada de un equipo usa CASE WHEN con orden numérico:
	          CASE fp.fase WHEN 'GRUPOS' THEN 1 WHEN 'OCTAVOS' THEN 2 WHEN 'CUARTOS' THEN 3 WHEN 'SEMIFINAL' THEN 4 WHEN 'FINAL' THEN 5 ELSE 0 END
	        - Para comparar equipos entre torneos usa Equipo.nombre como clave de cruce, no el id.
	        - Para equipos que aparecen en más de un torneo: Equipo JOIN Grupo JOIN Torneo y agrupa por Equipo.nombre HAVING COUNT(DISTINCT Torneo.id) > 1
	        - Para el campeón de un torneo: SELECT equipo FROM v_clasificados WHERE fase = 'FINAL' AND id_torneo = X
	        - Para rendimiento de un equipo por torneo: cruza v_tabla_posiciones filtrando por id_torneo
	        - Para comparar estadísticas entre torneos de un mismo equipo: usa UNION o subconsultas filtrando por id_torneo en cada rama
	        """;

	public String generarSQL(String preguntaUsuario) {
		try {
			String prompt = "Eres un experto en SQL para MySQL 8.0. Tu única tarea es generar una consulta SELECT válida.\n\n"
					+ "REGLAS ESTRICTAS:\n"
					+ "1. Responde ÚNICAMENTE con la consulta SQL, sin explicaciones, sin markdown, sin backticks.\n"
					+ "2. Solo puedes generar sentencias SELECT.\n"
					+ "3. Usa únicamente las tablas y vistas del esquema dado.\n"
					+ "4. Si la pregunta no se puede responder con el esquema, responde exactamente: ERROR_NO_APLICABLE\n"
					+ "5. No escapes caracteres especiales. Usa > en lugar de \\u003e, "
					+ "< en lugar de \\u003c, = en lugar de \\u003d. Escribe SQL plano sin escape Unicode.\n\n"
					+ "ESQUEMA:\n" + SCHEMA + "\n" + "PREGUNTA DEL USUARIO:\n" + preguntaUsuario;

			String body = "{\"contents\":[{\"parts\":[{\"text\":" + toJson(prompt) + "}]}]}";

			URL url = new URI(ENDPOINT).toURL();
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
			conn.setDoOutput(true);

			try (OutputStream os = conn.getOutputStream()) {
				os.write(body.getBytes(StandardCharsets.UTF_8));
			}

			int status = conn.getResponseCode();
			InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();

			String respuestaCompleta = new String(is.readAllBytes(), StandardCharsets.UTF_8);

			// System.out.println("=== HTTP STATUS: " + status);
			// System.out.println("=== RESPUESTA COMPLETA ===");
			// System.out.println(respuestaCompleta);
			// System.out.println("=========================");
			System.out.println("=== HTTP STATUS: " + status + " ===");
			String sql = extraerTexto(respuestaCompleta).trim();

			System.out.println("=== Consulta Encontrada y Usada ===\n" + sql + "\n===================");
			return sql;

		} catch (Exception e) {
			e.printStackTrace();
			return "ERROR_NO_APLICABLE";
		}
	}

	private String extraerTexto(String json) {
		int idx = json.indexOf("\"text\":");
		if (idx == -1)
			return "ERROR_NO_APLICABLE";

		int cursor = idx + 7;
		while (cursor < json.length() && json.charAt(cursor) != '"')
			cursor++;
		if (cursor >= json.length())
			return "ERROR_NO_APLICABLE";
		cursor++;

		StringBuilder sb = new StringBuilder();
		while (cursor < json.length()) {
			char c = json.charAt(cursor);
			if (c == '\\' && cursor + 1 < json.length()) {
				char next = json.charAt(cursor + 1);
				switch (next) {
				case 'n' -> {
					sb.append('\n');
					cursor += 2;
				}
				case 't' -> {
					sb.append('\t');
					cursor += 2;
				}
				case '"' -> {
					sb.append('"');
					cursor += 2;
				}
				case '\\' -> {
					sb.append('\\');
					cursor += 2;
				}
				case 'u' -> {
					if (cursor + 5 < json.length()) {
						String hex = json.substring(cursor + 2, cursor + 6);
						try {
							char unicode = (char) Integer.parseInt(hex, 16);
							sb.append(unicode);
							cursor += 6;
						} catch (NumberFormatException ex) {
							sb.append(next);
							cursor += 2;
						}
					} else {
						sb.append(next);
						cursor += 2;
					}
				}
				default -> {
					sb.append(next);
					cursor += 2;
				}
				}
			} else if (c == '"') {
				break;
			} else {
				sb.append(c);
				cursor++;
			}
		}

		String resultado = sb.toString().trim();
		resultado = resultado.replaceAll("(?i)^```sql", "").replaceAll("(?i)^```", "").replaceAll("```$", "").trim();

		return resultado.isEmpty() ? "ERROR_NO_APLICABLE" : resultado;
	}

	private String toJson(String texto) {
		return "\"" + texto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
				.replace("\t", "\\t") + "\"";
	}
}