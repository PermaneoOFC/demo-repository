package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CadastroAlunoEntrada(
        @NotBlank @Size(max=150) String nome,
        @NotBlank @Size(max=100) String numeroMatricula,
        @Past LocalDate dataNascimento,
        @Email @Size(max=150) String email,
        @Size(max=20) String telefone,
        @NotNull @Positive Integer idTurma,
        @NotNull LocalDate dataIngresso,
        @NotBlank @Size(max=150) String nomeResponsavel,
        @NotBlank @Size(max=20) String contatoResponsavel,
        @Positive Integer idUsuario) {}
