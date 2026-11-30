package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "alerta")
public class Alerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta")
    private Integer idAlerta;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "id_aluno", nullable = false)
    private Integer idAluno;

    @Column(name = "id_regra")
    private Integer idRegra;

    @Column(name = "id_acompanhamento")
    private Integer idAcompanhamento;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "mensagem", nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "tipo_alerta", nullable = false, length = 50)
    private String tipoAlerta;

    @Column(name = "prioridade", length = 20)
    private String prioridade = "NORMAL";

    @Column(name = "status_alerta", length = 30)
    private String statusAlerta = "PENDENTE";

    @Column(name = "percentual_faltas", precision = 5, scale = 2)
    private BigDecimal percentualFaltas;

    @Column(name = "limite_aplicado", precision = 5, scale = 2)
    private BigDecimal limiteAplicado;

    @Column(name = "periodo_inicio")
    private LocalDate periodoInicio;

    @Column(name = "periodo_fim")
    private LocalDate periodoFim;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @Column(name = "data_resolucao")
    private LocalDateTime dataResolucao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_regra", insertable = false, updatable = false)
    private RegraAlertaFrequencia regra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", insertable = false, updatable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_acompanhamento", insertable = false, updatable = false)
    private Acompanhamento acompanhamento;
}
