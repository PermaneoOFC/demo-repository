package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;

public record TurmaEntrada(
        @NotBlank @Size(max = 100) String nomeTurma,
        @NotNull @Min(1901) @Max(2155) Integer anoLetivo,
        @Size(max = 30) String turno,
        @Size(max = 50) String serie,
        Boolean ativa,
        @Min(1) @Max(1000) Integer capacidadeMaxima,
        @Size(max = 50) String sala,
        @Positive Integer idProfessorResponsavel) {}
