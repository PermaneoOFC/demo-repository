package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;

public record AlunoResponsavelEntrada(
        @NotNull @Positive Integer idAluno,
        @NotNull @Positive Integer idResponsavel,
        @Size(max = 50) String parentesco,
        Boolean recebeNotificacao) {}
