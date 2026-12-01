package permaneo.backEnd.dto;

import permaneo.backEnd.model.ResultadoAvaliacao;
import java.math.BigDecimal;

public record ResultadoAvaliacaoSaida(
        Integer idResultado,
        Integer idAvaliacao,
        Integer idMatricula,
        BigDecimal nota,
        String observacao) {
    public static ResultadoAvaliacaoSaida de(ResultadoAvaliacao registro) {
        return new ResultadoAvaliacaoSaida(
                registro.getIdResultado(),
                registro.getIdAvaliacao(),
                registro.getIdMatricula(),
                registro.getNota(),
                registro.getObservacao());
    }
}
