package permaneo.backEnd.dto;

import permaneo.backEnd.model.Turma;

public record TurmaSaida(
        Integer idTurma,
        Integer idInstituicao,
        String nomeTurma,
        Integer anoLetivo,
        String turno,
        String serie,
        Boolean ativa,
        Integer capacidadeMaxima,
        String sala,
        Integer idProfessorResponsavel) {
    public static TurmaSaida de(Turma registro) {
        return new TurmaSaida(
                registro.getIdTurma(),
                registro.getIdInstituicao(),
                registro.getNomeTurma(),
                registro.getAnoLetivo(),
                registro.getTurno(),
                registro.getSerie(),
                registro.getAtiva(),
                registro.getCapacidadeMaxima(),
                registro.getSala(),
                registro.getIdProfessorResponsavel());
    }
}
