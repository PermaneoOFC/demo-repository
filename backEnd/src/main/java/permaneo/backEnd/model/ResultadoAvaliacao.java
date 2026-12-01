package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "resultado_avaliacao", uniqueConstraints = {@UniqueConstraint(name = "uq_resultado", columnNames = {"id_avaliacao", "id_matricula"})})
public class ResultadoAvaliacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado")
    private Integer idResultado;

    @Column(name = "id_avaliacao", nullable = false)
    private Integer idAvaliacao;

    @Column(name = "id_matricula", nullable = false)
    private Integer idMatricula;

    @Column(name = "nota", nullable = false, precision = 6, scale = 2)
    private BigDecimal nota;

    @Column(name = "observacao", columnDefinition = "TEXT")
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_avaliacao", insertable = false, updatable = false)
    private Avaliacao avaliacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_matricula", insertable = false, updatable = false)
    private Matricula matricula;
}
