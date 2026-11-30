package permaneo.backEnd.dto;

import permaneo.backEnd.model.Avaliacao;
import java.time.LocalDate;
import java.math.BigDecimal;

public record AvaliacaoSaida(
        Integer idAvaliacao,
        Integer idTurmaProfessor,
        String titulo,
        String tipo,
        String descricao,
        LocalDate dataAvaliacao,
        BigDecimal valorMaximo) {
    public static AvaliacaoSaida de(Avaliacao registro) {
        return new AvaliacaoSaida(
                registro.getIdAvaliacao(),
                registro.getIdTurmaProfessor(),
                registro.getTitulo(),
                registro.getTipo(),
                registro.getDescricao(),
                registro.getDataAvaliacao(),
                registro.getValorMaximo());
    }
}
