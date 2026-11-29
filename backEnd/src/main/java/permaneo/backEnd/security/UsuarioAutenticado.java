package permaneo.backEnd.security;

public class UsuarioAutenticado {

    private final String email;
    private final Integer idUsuario;
    private final Integer idInstituicao;
    private final Integer idPerfil;
    private final String perfil;

    public UsuarioAutenticado(
            String email,
            Integer idUsuario,
            Integer idInstituicao,
            Integer idPerfil,
            String perfil) {

        this.email = email;
        this.idUsuario = idUsuario;
        this.idInstituicao = idInstituicao;
        this.idPerfil = idPerfil;
        this.perfil = perfil;
    }

    public String getEmail() {
        return email;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public Integer getIdInstituicao() {
        return idInstituicao;
    }

    public Integer getIdPerfil() {
        return idPerfil;
    }

    public String getPerfil() {
        return perfil;
    }
}