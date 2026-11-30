package permaneo.backEnd.dto;

import permaneo.backEnd.model.AlertaDestinatario;
import java.time.LocalDateTime;

public record AlertaDestinatarioSaida(
        Integer idAlertaDestinatario,
        Integer idAlerta,
        Integer idUsuario,
        Integer idResponsavel,
        String canal,
        String statusEnvio,
        LocalDateTime dataEnvio,
        LocalDateTime dataVisualizacao,
        String mensagemErro, String titulo, String mensagem) {
    public static AlertaDestinatarioSaida de(AlertaDestinatario registro) {
        return new AlertaDestinatarioSaida(
                registro.getIdAlertaDestinatario(),
                registro.getIdAlerta(),
                registro.getIdUsuario(),
                registro.getIdResponsavel(),
                registro.getCanal(),
                registro.getStatusEnvio(),
                registro.getDataEnvio(),
                registro.getDataVisualizacao(),
                registro.getMensagemErro(),registro.getAlerta().getTitulo(),registro.getAlerta().getMensagem());
    }
}
