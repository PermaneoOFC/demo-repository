package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "professor", uniqueConstraints = {@UniqueConstraint(name = "uq_professor_codigo", columnNames = {"id_instituicao", "codigo_externo"})})
public class Professor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_professor")
    private Integer idProfessor;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "id_usuario", unique = true)
    private Integer idUsuario;

    @Column(name = "codigo_externo", length = 100)
    private String codigoExterno;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "especialidade", length = 100)
    private String especialidade;

    @Column(name = "ativo")
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", insertable = false, updatable = false)
    private Usuario usuario;
}
