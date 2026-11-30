package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;

public record AvaliacaoEntrada(
        @NotNull @Positive Integer idTurmaProfessor,
        @NotBlank @Size(max = 150) String titulo,
        @Size(max = 50) String tipo,
        String descricao,
        LocalDate dataAvaliacao,
        @Positive @Digits(integer = 4, fraction = 2) BigDecimal valorMaximo) {}
