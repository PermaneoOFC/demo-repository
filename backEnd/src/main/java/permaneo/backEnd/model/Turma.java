package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "turma", uniqueConstraints = {@UniqueConstraint(name = "uq_turma", columnNames = {"id_instituicao", "nome_turma", "ano_letivo"})})
public class Turma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turma")
    private Integer idTurma;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "nome_turma", nullable = false, length = 100)
    private String nomeTurma;

    @Column(name = "ano_letivo", nullable = false, columnDefinition = "YEAR")
    private Integer anoLetivo;

    @Column(name = "turno", length = 30)
    private String turno;

    @Column(name = "serie", length = 50)
    private String serie;

    @Column(name = "capacidade_maxima")
    private Integer capacidadeMaxima;

    @Column(name = "sala", length = 50)
    private String sala;

    @Column(name = "id_professor_responsavel")
    private Integer idProfessorResponsavel;

    @Column(name = "ativa")
    private Boolean ativa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;
}
