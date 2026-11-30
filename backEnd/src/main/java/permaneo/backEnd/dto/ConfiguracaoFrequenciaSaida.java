package permaneo.backEnd.dto;

import permaneo.backEnd.model.ConfiguracaoFrequencia;
import java.math.BigDecimal;

public record ConfiguracaoFrequenciaSaida(
        Integer idConfiguracao,
        Integer idInstituicao,
        BigDecimal limitePercentual,
        Integer aulasMinimas,
        Boolean considerarJustificadas,
        Boolean ativa) {
    public static ConfiguracaoFrequenciaSaida de(ConfiguracaoFrequencia registro) {
        return new ConfiguracaoFrequenciaSaida(
                registro.getIdConfiguracao(),
                registro.getIdInstituicao(),
                registro.getLimitePercentual(),
                registro.getAulasMinimas(),
                registro.getConsiderarJustificadas(),
                registro.getAtiva());
    }
}
