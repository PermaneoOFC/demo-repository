package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;

public record ProfessorEntrada(
        @Positive Integer idUsuario,
        @Size(max = 100) String codigoExterno,
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 150) @Email String email,
        @Size(max = 100) String especialidade,
        Boolean ativo) {}
