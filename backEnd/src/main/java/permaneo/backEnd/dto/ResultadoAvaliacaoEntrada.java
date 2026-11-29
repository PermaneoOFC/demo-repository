package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ResultadoAvaliacaoEntrada(
        @NotNull @Positive Integer idAvaliacao,
        @NotNull @Positive Integer idMatricula,
        @NotNull @PositiveOrZero @Digits(integer = 4, fraction = 2) BigDecimal nota,
        String observacao) {}
