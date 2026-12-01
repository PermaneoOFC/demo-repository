package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record TurmaProfessorEntrada(
        @NotNull @Positive Integer idProfessor,
        @NotNull @Positive Integer idTurma,
        @NotNull @Positive Integer idDisciplina,
        LocalDate dataAtribuicao) {}
