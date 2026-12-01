package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record AulaEntrada(
        @NotNull @Positive Integer idTurmaProfessor,
        @NotNull LocalDate dataAula,
        @Positive Integer numeroAula,
        @Size(max = 255) String conteudo,
        String observacao) {}
