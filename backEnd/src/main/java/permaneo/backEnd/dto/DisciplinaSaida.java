package permaneo.backEnd.dto;

import permaneo.backEnd.model.Disciplina;

public record DisciplinaSaida(
        Integer idDisciplina,
        Integer idInstituicao,
        String nomeDisciplina,
        String descricao) {
    public static DisciplinaSaida de(Disciplina registro) {
        return new DisciplinaSaida(
                registro.getIdDisciplina(),
                registro.getIdInstituicao(),
                registro.getNomeDisciplina(),
                registro.getDescricao());
    }
}
