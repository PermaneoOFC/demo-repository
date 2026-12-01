package permaneo.backEnd.dto;

import permaneo.backEnd.model.Professor;

public record ProfessorSaida(
        Integer idProfessor,
        Integer idInstituicao,
        Integer idUsuario,
        String codigoExterno,
        String nome,
        String email,
        String especialidade,
        Boolean ativo) {
    public static ProfessorSaida de(Professor registro) {
        return new ProfessorSaida(
                registro.getIdProfessor(),
                registro.getIdInstituicao(),
                registro.getIdUsuario(),
                registro.getCodigoExterno(),
                registro.getNome(),
                registro.getEmail(),
                registro.getEspecialidade(),
                registro.getAtivo());
    }
}
