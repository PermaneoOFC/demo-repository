package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record AlunoEntrada(
        @Positive Integer idUsuario,
        @Size(max = 100) String codigoExterno,
        @NotBlank @Size(max = 150) String nome,
        LocalDate dataNascimento,
        @Size(max = 150) @Email String email,
        Boolean ativo,
        @Size(max = 20) String telefone) {}
