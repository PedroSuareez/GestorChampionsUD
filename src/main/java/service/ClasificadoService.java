package service;

import model.TablaPosiciones;
import repository.ClasificadoRepository;
import java.util.List;

public class ClasificadoService {

    private final ClasificadoRepository repo = new ClasificadoRepository();

    public List<TablaPosiciones> tablaPorTorneo(int idTorneo) {
        return repo.tablaPorTorneo(idTorneo);
    }
}