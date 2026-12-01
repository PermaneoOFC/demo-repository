package permaneo.backEnd.dto;

import permaneo.backEnd.model.Matricula;
import java.time.LocalDate;

public record MatriculaSaida(
        Integer idMatricula,
        Integer idAluno,
        Integer idTurma,
        LocalDate dataMatricula,
        String statusMatricula) {
    public static MatriculaSaida de(Matricula registro) {
        return new MatriculaSaida(
                registro.getIdMatricula(),
                registro.getIdAluno(),
                registro.getIdTurma(),
                registro.getDataMatricula(),
                registro.getStatusMatricula());
    }
}
