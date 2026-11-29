package permaneo.backEnd.dto;

import permaneo.backEnd.model.Frequencia;
import java.time.LocalDateTime;

public record FrequenciaSaida(
        Integer idFrequencia,
        Integer idAula,
        Integer idMatricula,
        String statusFrequencia,
        String justificativa,
        Integer registradoPor,
        LocalDateTime dataRegistro) {
    public static FrequenciaSaida de(Frequencia registro) {
        return new FrequenciaSaida(
                registro.getIdFrequencia(),
                registro.getIdAula(),
                registro.getIdMatricula(),
                registro.getStatusFrequencia(),
                registro.getJustificativa(),
                registro.getRegistradoPor(),
                registro.getDataRegistro());
    }
}
