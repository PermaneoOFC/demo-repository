package permaneo.backEnd.dto;

import permaneo.backEnd.model.TurmaProfessor;
import java.time.LocalDate;

public record TurmaProfessorSaida(
        Integer idTurmaProfessor,
        Integer idProfessor,
        Integer idTurma,
        Integer idDisciplina,
        LocalDate dataAtribuicao) {
    public static TurmaProfessorSaida de(TurmaProfessor registro) {
        return new TurmaProfessorSaida(
                registro.getIdTurmaProfessor(),
                registro.getIdProfessor(),
                registro.getIdTurma(),
                registro.getIdDisciplina(),
                registro.getDataAtribuicao());
    }
}
