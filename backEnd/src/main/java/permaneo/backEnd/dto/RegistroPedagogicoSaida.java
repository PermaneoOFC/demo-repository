package permaneo.backEnd.dto;

import permaneo.backEnd.model.RegistroPedagogico;
import java.time.LocalDateTime;

public record RegistroPedagogicoSaida(
        Integer idRegistro,
        Integer idInstituicao,
        Integer idAluno,
        Integer idProfessor,
        String tipoRegistro,
        String descricao,
        LocalDateTime dataRegistro) {
    public static RegistroPedagogicoSaida de(RegistroPedagogico registro) {
        return new RegistroPedagogicoSaida(
                registro.getIdRegistro(),
                registro.getIdInstituicao(),
                registro.getIdAluno(),
                registro.getIdProfessor(),
                registro.getTipoRegistro(),
                registro.getDescricao(),
                registro.getDataRegistro());
    }
}
