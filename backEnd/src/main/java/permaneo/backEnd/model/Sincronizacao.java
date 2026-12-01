package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sincronizacao")
public class Sincronizacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sincronizacao")
    private Integer idSincronizacao;

    @Column(name = "id_integracao", nullable = false)
    private Integer idIntegracao;

    @Column(name = "tipo_operacao", nullable = false, length = 50)
    private String tipoOperacao;

    @Column(name = "status_sincronizacao", nullable = false, length = 30)
    private String statusSincronizacao;

    @Column(name = "data_inicio")
    private LocalDateTime dataInicio = LocalDateTime.now();

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    @Column(name = "quantidade_registros")
    private Integer quantidadeRegistros = 0;

    @Column(name = "mensagem_erro", columnDefinition = "TEXT")
    private String mensagemErro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_integracao", insertable = false, updatable = false)
    private Integracao integracao;
}
