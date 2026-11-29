package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;

public record ResponsavelEntrada(
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 150) @Email String email,
        @Size(max = 20) String telefone,
        Boolean ativo) {}
