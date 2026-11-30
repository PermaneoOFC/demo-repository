package permaneo.backEnd.dto;

import permaneo.backEnd.model.Aluno;
import java.time.LocalDate;

public record AlunoSaida(
        Integer idAluno,
        Integer idInstituicao,
        Integer idUsuario,
        String codigoExterno,
        String nome,
        LocalDate dataNascimento,
        String email,
        Boolean ativo,
        String telefone) {
    public static AlunoSaida de(Aluno registro) {
        return new AlunoSaida(
                registro.getIdAluno(),
                registro.getIdInstituicao(),
                registro.getIdUsuario(),
                registro.getCodigoExterno(),
                registro.getNome(),
                registro.getDataNascimento(),
                registro.getEmail(),
                registro.getAtivo(),
                registro.getTelefone());
    }
}
