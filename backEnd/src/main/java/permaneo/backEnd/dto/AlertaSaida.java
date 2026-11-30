package permaneo.backEnd.dto;

import permaneo.backEnd.model.Alerta;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.math.BigDecimal;

public record AlertaSaida(
        Integer idAlerta,
        Integer idInstituicao,
        Integer idAluno,
        Integer idRegra,
        Integer idAcompanhamento,
        String titulo,
        String mensagem,
        String tipoAlerta,
        String prioridade,
        String statusAlerta,
        BigDecimal percentualFaltas,
        BigDecimal limiteAplicado,
        LocalDate periodoInicio,
        LocalDate periodoFim,
        LocalDateTime dataCriacao,
        LocalDateTime dataResolucao, Boolean exigeAvaliacaoInstitucional) {
    public static AlertaSaida de(Alerta registro) {
        return new AlertaSaida(
                registro.getIdAlerta(),
                registro.getIdInstituicao(),
                registro.getIdAluno(),
                registro.getIdRegra(),
                registro.getIdAcompanhamento(),
                registro.getTitulo(),
                registro.getMensagem(),
                registro.getTipoAlerta(),
                registro.getPrioridade(),
                registro.getStatusAlerta(),
                registro.getPercentualFaltas(),
                registro.getLimiteAplicado(),
                registro.getPeriodoInicio(),
                registro.getPeriodoFim(),
                registro.getDataCriacao(),
                registro.getDataResolucao(), registro.getRegra() != null && Boolean.TRUE.equals(registro.getRegra().getExigeAvaliacaoInstitucional()));
    }
}
