package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "turma_professor", uniqueConstraints = {@UniqueConstraint(name = "uq_turma_professor_disciplina", columnNames = {"id_professor", "id_turma", "id_disciplina"})})
public class TurmaProfessor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turma_professor")
    private Integer idTurmaProfessor;

    @Column(name = "id_professor", nullable = false)
    private Integer idProfessor;

    @Column(name = "id_turma", nullable = false)
    private Integer idTurma;

    @Column(name = "id_disciplina", nullable = false)
    private Integer idDisciplina;

    @Column(name = "data_atribuicao")
    private LocalDate dataAtribuicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_professor", insertable = false, updatable = false)
    private Professor professor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_turma", insertable = false, updatable = false)
    private Turma turma;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_disciplina", insertable = false, updatable = false)
    private Disciplina disciplina;
}
