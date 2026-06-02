package repository;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ConsultasPredeterminadas {

	private static final String RUTA = "C:/Users/PEDRO_SUAREZ/consultas_predeterminadas.json";
    private static final AtomicInteger contador = new AtomicInteger(1);

    public void registrar(String pregunta, String sql) {
        try {
            File archivo = new File(RUTA);
            
            if (!archivo.exists()) {
                inicializar();
            }

            String entrada = "  {\n"
                + "    \"id\": " + contador.getAndIncrement() + ",\n"
                + "    \"pregunta\": \"" + escapar(pregunta) + "\",\n"
                + "    \"sql\": \"" + escapar(sql) + "\"\n"
                + "  },\n";

            Files.writeString(
                Path.of(RUTA),
                entrada,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void inicializar() throws IOException {
        String cabecera = "[\n";
        Files.writeString(Path.of(RUTA), cabecera,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING);
    }

    private String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", " ")
                    .replace("\r", "");
    }
}