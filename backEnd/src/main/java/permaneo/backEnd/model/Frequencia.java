package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "frequencia", uniqueConstraints = {@UniqueConstraint(name = "uq_frequencia", columnNames = {"id_aula", "id_matricula"})})
public class Frequencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_frequencia")
    private Integer idFrequencia;

    @Column(name = "id_aula", nullable = false)
    private Integer idAula;

    @Column(name = "id_matricula", nullable = false)
    private Integer idMatricula;

    @Column(name = "status_frequencia", nullable = false, length = 20)
    private String statusFrequencia;

    @Column(name = "justificativa", length = 255)
    private String justificativa;

    @Column(name = "registrado_por")
    private Integer registradoPor;

    @Column(name = "data_registro")
    private LocalDateTime dataRegistro = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aula", insertable = false, updatable = false)
    private Aula aula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_matricula", insertable = false, updatable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por", insertable = false, updatable = false)
    private Usuario autor;
}
