package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "aluno_responsavel", uniqueConstraints = {@UniqueConstraint(name = "uq_aluno_responsavel", columnNames = {"id_aluno", "id_responsavel"})})
public class AlunoResponsavel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aluno_responsavel")
    private Integer idAlunoResponsavel;

    @Column(name = "id_aluno", nullable = false)
    private Integer idAluno;

    @Column(name = "id_responsavel", nullable = false)
    private Integer idResponsavel;

    @Column(name = "parentesco", length = 50)
    private String parentesco;

    @Column(name = "recebe_notificacao")
    private Boolean recebeNotificacao = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", insertable = false, updatable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_responsavel", insertable = false, updatable = false)
    private Responsavel responsavel;
}
