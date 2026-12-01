package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;

public record DisciplinaEntrada(
        @NotBlank @Size(max = 100) String nomeDisciplina,
        @Size(max = 255) String descricao) {}
