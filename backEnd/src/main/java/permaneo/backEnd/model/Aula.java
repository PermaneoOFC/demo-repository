package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "aula")
public class Aula {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aula")
    private Integer idAula;

    @Column(name = "id_turma_professor", nullable = false)
    private Integer idTurmaProfessor;

    @Column(name = "data_aula", nullable = false)
    private LocalDate dataAula;

    @Column(name = "numero_aula")
    private Integer numeroAula;

    @Column(name = "conteudo", length = 255)
    private String conteudo;

    @Column(name = "observacao", columnDefinition = "TEXT")
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_turma_professor", insertable = false, updatable = false)
    private TurmaProfessor turmaProfessor;
}
