package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "avaliacao")
public class Avaliacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_avaliacao")
    private Integer idAvaliacao;

    @Column(name = "id_turma_professor", nullable = false)
    private Integer idTurmaProfessor;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "tipo", length = 50)
    private String tipo;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_avaliacao")
    private LocalDate dataAvaliacao;

    @Column(name = "valor_maximo", precision = 6, scale = 2)
    private BigDecimal valorMaximo = new BigDecimal("10.00");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_turma_professor", insertable = false, updatable = false)
    private TurmaProfessor turmaProfessor;
}
