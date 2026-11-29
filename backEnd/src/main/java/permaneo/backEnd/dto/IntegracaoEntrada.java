package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record IntegracaoEntrada(
        @NotBlank @Size(max = 150) String nomeSistema,
        @NotBlank @Size(max = 50) String tipoIntegracao,
        @Size(max = 255) String enderecoApi,
        Boolean ativa) {}
