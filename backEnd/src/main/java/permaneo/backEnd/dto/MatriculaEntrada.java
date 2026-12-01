package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MatriculaEntrada(
        @NotNull @Positive Integer idAluno,
        @NotNull @Positive Integer idTurma,
        @NotNull LocalDate dataMatricula,
        @Size(max = 30) @Pattern(regexp = "ATIVA|INATIVA|TRANSFERIDA|CONCLUIDA|CANCELADA") String statusMatricula) {}
