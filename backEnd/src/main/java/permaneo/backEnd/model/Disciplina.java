package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "disciplina", uniqueConstraints = {@UniqueConstraint(name = "uq_disciplina", columnNames = {"id_instituicao", "nome_disciplina"})})
public class Disciplina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_disciplina")
    private Integer idDisciplina;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "nome_disciplina", nullable = false, length = 100)
    private String nomeDisciplina;

    @Column(name = "descricao", length = 255)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;
}
