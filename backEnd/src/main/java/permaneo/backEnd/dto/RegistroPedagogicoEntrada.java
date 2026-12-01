package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record RegistroPedagogicoEntrada(
        @NotNull @Positive Integer idAluno,
        @NotNull @Positive Integer idProfessor,
        @Size(max = 50) String tipoRegistro,
        @NotBlank String descricao) {}
