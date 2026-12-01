package permaneo.backEnd.dto;

import permaneo.backEnd.model.Sincronizacao;
import java.time.LocalDateTime;

public record SincronizacaoSaida(
        Integer idSincronizacao,
        Integer idIntegracao,
        String tipoOperacao,
        String statusSincronizacao,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        Integer quantidadeRegistros,
        String mensagemErro) {
    public static SincronizacaoSaida de(Sincronizacao registro) {
        return new SincronizacaoSaida(
                registro.getIdSincronizacao(),
                registro.getIdIntegracao(),
                registro.getTipoOperacao(),
                registro.getStatusSincronizacao(),
                registro.getDataInicio(),
                registro.getDataFim(),
                registro.getQuantidadeRegistros(),
                registro.getMensagemErro());
    }
}
