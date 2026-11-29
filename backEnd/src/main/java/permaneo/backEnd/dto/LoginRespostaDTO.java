
package permaneo.backEnd.dto;

public record LoginRespostaDTO(
        String token,
        String tipo,
        Integer idUsuario,
        String nomeUsuario,
        String emailUsuario,
        Integer idInstituicao,
        Integer idPerfil,
        String nomePerfil
) {}
