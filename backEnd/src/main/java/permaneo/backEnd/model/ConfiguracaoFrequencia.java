package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@org.hibernate.annotations.Check(constraints="limite_percentual > 0 AND limite_percentual <= 100 AND aulas_minimas >= 1")
@Entity
@Table(name = "configuracao_frequencia", uniqueConstraints = {@UniqueConstraint(name = "uq_config_instituicao", columnNames = {"id_instituicao"})})
public class ConfiguracaoFrequencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_configuracao")
    private Integer idConfiguracao;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "limite_percentual", nullable = false, precision = 5, scale = 2)
    private BigDecimal limitePercentual = new BigDecimal("25.00");

    @Column(name = "aulas_minimas", nullable = false)
    private Integer aulasMinimas = 1;

    @Column(name = "considerar_justificadas")
    private Boolean considerarJustificadas = true;

    @Column(name = "ativa")
    private Boolean ativa = true;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;
}
