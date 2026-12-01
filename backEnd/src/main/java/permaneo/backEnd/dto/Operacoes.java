package permaneo.backEnd.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class Operacoes {
    private Operacoes() {}
    public record Periodo(@NotNull Integer idAluno, @NotNull LocalDate inicio, @NotNull LocalDate fim) {}
    public record Vinculo(@NotNull Integer idUsuario, @NotNull Integer idPerfil) {}
    public record PerfilUsuario(@NotNull Integer idPerfil) {}
    public record Conta(@NotBlank @Size(max=150) String nomeUsuario, @NotBlank @Email @Size(max=150) String emailUsuario) {}
    public record Ativacao(@NotNull Boolean ativo) {}
    public record Titular(@NotNull Integer idAcompanhamento) {}
    public record Intervencao(@NotBlank @Size(max=4000) String descricao) {}
    public record Andamento(@Pattern(regexp="ABERTO|EM_ANDAMENTO|ENCERRADO") String status,
                            @Pattern(regexp="BAIXA|NORMAL|MEDIA|ALTA|CRITICA") String prioridade, Integer idResponsavel) {}
    public record Finalizacao(@NotNull @PositiveOrZero Integer quantidadeRegistros, @Size(max=2000) String mensagemErro) {}
    public record Entrega(@NotNull Boolean sucesso, @Size(max=2000) String mensagemErro) {}
    public record InstituicaoEntrada(@NotBlank @Size(max=150) String nomeInstituicao,
            @NotBlank @Size(max=18) String cnpjInstituicao, @NotBlank @Email @Size(max=150) String emailInstituicao,
            @NotBlank @Size(max=20) String telefoneInstituicao) {}
}
