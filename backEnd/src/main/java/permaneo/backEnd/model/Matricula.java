package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "matricula", uniqueConstraints = {@UniqueConstraint(name = "uq_aluno_turma", columnNames = {"id_aluno", "id_turma"})})
public class Matricula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula")
    private Integer idMatricula;

    @Column(name = "id_aluno", nullable = false)
    private Integer idAluno;

    @Column(name = "id_turma", nullable = false)
    private Integer idTurma;

    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula;

    @Column(name = "status_matricula", length = 30)
    private String statusMatricula = "ATIVA";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", insertable = false, updatable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_turma", insertable = false, updatable = false)
    private Turma turma;
}
