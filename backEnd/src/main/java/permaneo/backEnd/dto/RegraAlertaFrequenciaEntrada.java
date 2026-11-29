package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RegraAlertaFrequenciaEntrada(
        @NotNull @DecimalMax("100") @PositiveOrZero @Digits(integer = 3, fraction = 2) BigDecimal percentualFaltas,
        @NotBlank @Size(max = 30) String nivelAlerta,
        @NotBlank @Size(max = 20) @Pattern(regexp = "BAIXA|NORMAL|MEDIA|ALTA|CRITICA") String prioridade,
        Boolean notificarAluno,
        Boolean notificarResponsavel,
        Boolean notificarCoordenacao,
        Boolean exigeAvaliacaoInstitucional,
        @NotBlank @Size(max = 500) String acaoRecomendada,
        Boolean ativa) {}
