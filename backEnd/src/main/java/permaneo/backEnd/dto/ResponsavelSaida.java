package permaneo.backEnd.dto;

import permaneo.backEnd.model.Responsavel;

public record ResponsavelSaida(
        Integer idResponsavel,
        Integer idInstituicao,
        String nome,
        String email,
        String telefone,
        Boolean ativo) {
    public static ResponsavelSaida de(Responsavel registro) {
        return new ResponsavelSaida(
                registro.getIdResponsavel(),
                registro.getIdInstituicao(),
                registro.getNome(),
                registro.getEmail(),
                registro.getTelefone(),
                registro.getAtivo());
    }
}
