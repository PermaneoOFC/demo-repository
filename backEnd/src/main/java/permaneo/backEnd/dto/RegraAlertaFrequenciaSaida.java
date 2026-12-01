package permaneo.backEnd.dto;

import permaneo.backEnd.model.RegraAlertaFrequencia;
import java.math.BigDecimal;

public record RegraAlertaFrequenciaSaida(
        Integer idRegra,
        Integer idInstituicao,
        BigDecimal percentualFaltas,
        String nivelAlerta,
        String prioridade,
        Boolean notificarAluno,
        Boolean notificarResponsavel,
        Boolean notificarCoordenacao,
        Boolean exigeAvaliacaoInstitucional,
        String acaoRecomendada,
        Boolean ativa) {
    public static RegraAlertaFrequenciaSaida de(RegraAlertaFrequencia registro) {
        return new RegraAlertaFrequenciaSaida(
                registro.getIdRegra(),
                registro.getIdInstituicao(),
                registro.getPercentualFaltas(),
                registro.getNivelAlerta(),
                registro.getPrioridade(),
                registro.getNotificarAluno(),
                registro.getNotificarResponsavel(),
                registro.getNotificarCoordenacao(),
                registro.getExigeAvaliacaoInstitucional(),
                registro.getAcaoRecomendada(),
                registro.getAtiva());
    }
}
