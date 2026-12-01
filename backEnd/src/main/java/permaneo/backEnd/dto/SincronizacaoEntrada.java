package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record SincronizacaoEntrada(
        @NotNull @Positive Integer idIntegracao,
        @NotBlank @Size(max = 50) String tipoOperacao) {}
