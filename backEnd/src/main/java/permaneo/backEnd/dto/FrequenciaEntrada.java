package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"registradoPor"})
public record FrequenciaEntrada(
        @NotNull @Positive Integer idAula,
        @NotNull @Positive Integer idMatricula,
        @NotBlank @Size(max = 20) @Pattern(regexp = "PRESENTE|FALTA|JUSTIFICADA|FALTA_JUSTIFICADA") String statusFrequencia,
        @Size(max = 255) String justificativa) {}
