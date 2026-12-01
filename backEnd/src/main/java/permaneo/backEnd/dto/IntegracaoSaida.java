package permaneo.backEnd.dto;

import permaneo.backEnd.model.Integracao;
import java.time.LocalDateTime;

public record IntegracaoSaida(
        Integer idIntegracao,
        Integer idInstituicao,
        String nomeSistema,
        String tipoIntegracao,
        String enderecoApi,
        Boolean ativa,
        LocalDateTime dataCadastro) {
    public static IntegracaoSaida de(Integracao registro) {
        return new IntegracaoSaida(
                registro.getIdIntegracao(),
                registro.getIdInstituicao(),
                registro.getNomeSistema(),
                registro.getTipoIntegracao(),
                registro.getEnderecoApi(),
                registro.getAtiva(),
                registro.getDataCadastro());
    }
}
