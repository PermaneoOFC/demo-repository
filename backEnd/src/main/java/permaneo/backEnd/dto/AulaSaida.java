package permaneo.backEnd.dto;

import permaneo.backEnd.model.Aula;
import java.time.LocalDate;

public record AulaSaida(
        Integer idAula,
        Integer idTurmaProfessor,
        LocalDate dataAula,
        Integer numeroAula,
        String conteudo,
        String observacao) {
    public static AulaSaida de(Aula registro) {
        return new AulaSaida(
                registro.getIdAula(),
                registro.getIdTurmaProfessor(),
                registro.getDataAula(),
                registro.getNumeroAula(),
                registro.getConteudo(),
                registro.getObservacao());
    }
}
