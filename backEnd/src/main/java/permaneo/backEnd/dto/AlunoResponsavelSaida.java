package permaneo.backEnd.dto;

import permaneo.backEnd.model.AlunoResponsavel;

public record AlunoResponsavelSaida(
        Integer idAlunoResponsavel,
        Integer idAluno,
        Integer idResponsavel,
        String parentesco,
        Boolean recebeNotificacao) {
    public static AlunoResponsavelSaida de(AlunoResponsavel registro) {
        return new AlunoResponsavelSaida(
                registro.getIdAlunoResponsavel(),
                registro.getIdAluno(),
                registro.getIdResponsavel(),
                registro.getParentesco(),
                registro.getRecebeNotificacao());
    }
}
