package permaneo.backEnd.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario_instituicao", uniqueConstraints = @UniqueConstraint(name="uq_usuario_instituicao",columnNames={"id_usuario","id_instituicao"}))
public class UsuarioInstituicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario_instituicao")
    private Integer idUsuarioInstituicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", nullable = false)
    private Instituicao instituicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil", nullable = false)
    private Perfil perfil;

    @Column(
            name = "data_vinculo",
            insertable = false,
            updatable = false
    )
    private LocalDateTime dataVinculo;

    public UsuarioInstituicao() {
    }

    public Integer getIdUsuarioInstituicao() {
        return idUsuarioInstituicao;
    }

    public void setIdUsuarioInstituicao(Integer idUsuarioInstituicao) {
        this.idUsuarioInstituicao = idUsuarioInstituicao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Instituicao getInstituicao() {
        return instituicao;
    }

    public void setInstituicao(Instituicao instituicao) {
        this.instituicao = instituicao;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }

    public LocalDateTime getDataVinculo() {
        return dataVinculo;
    }
}
