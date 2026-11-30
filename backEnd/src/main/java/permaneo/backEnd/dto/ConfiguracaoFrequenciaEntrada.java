package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ConfiguracaoFrequenciaEntrada(
        @DecimalMax("100") @Positive @Digits(integer = 3, fraction = 2) BigDecimal limitePercentual,
        @Positive Integer aulasMinimas,
        Boolean considerarJustificadas,
        Boolean ativa) {}
