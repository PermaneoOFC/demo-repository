package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@org.hibernate.annotations.Check(constraints="percentual_faltas BETWEEN 0 AND 100")
@Entity
@Table(name = "regra_alerta_frequencia", uniqueConstraints = {@UniqueConstraint(name = "uk_regra_percentual", columnNames = {"id_instituicao", "percentual_faltas"})})
public class RegraAlertaFrequencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_regra")
    private Integer idRegra;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "percentual_faltas", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualFaltas;

    @Column(name = "nivel_alerta", nullable = false, length = 30)
    private String nivelAlerta;

    @Column(name = "prioridade", nullable = false, length = 20)
    private String prioridade;

    @Column(name = "notificar_aluno", nullable = false)
    private Boolean notificarAluno = true;

    @Column(name = "notificar_responsavel", nullable = false)
    private Boolean notificarResponsavel = false;

    @Column(name = "notificar_coordenacao", nullable = false)
    private Boolean notificarCoordenacao = false;

    @Column(name = "exige_avaliacao_institucional", nullable = false)
    private Boolean exigeAvaliacaoInstitucional = false;

    @Column(name = "acao_recomendada", nullable = false, length = 500)
    private String acaoRecomendada;

    @Column(name = "ativa", nullable = false)
    private Boolean ativa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;
}
