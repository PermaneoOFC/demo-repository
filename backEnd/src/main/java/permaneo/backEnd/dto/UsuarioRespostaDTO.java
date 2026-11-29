
package permaneo.backEnd.dto;

public record UsuarioRespostaDTO(
        Integer idUsuario,
        String nomeUsuario,
        String emailUsuario,
        Boolean ativo,
        Integer idInstituicao,
        Integer idPerfil
) {
}
