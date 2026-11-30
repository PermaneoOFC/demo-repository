package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@org.hibernate.annotations.Check(constraints="(id_usuario IS NOT NULL AND id_responsavel IS NULL) OR (id_usuario IS NULL AND id_responsavel IS NOT NULL)")
@Entity
@Table(name = "alerta_destinatario")
public class AlertaDestinatario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alerta_destinatario")
    private Integer idAlertaDestinatario;

    @Column(name = "id_alerta", nullable = false)
    private Integer idAlerta;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "id_responsavel")
    private Integer idResponsavel;

    @Column(name = "canal", nullable = false, length = 30)
    private String canal;

    @Column(name = "status_envio", length = 30)
    private String statusEnvio = "PENDENTE";

    @Column(name = "data_envio")
    private LocalDateTime dataEnvio;

    @Column(name = "data_visualizacao")
    private LocalDateTime dataVisualizacao;

    @Column(name = "mensagem_erro", columnDefinition = "TEXT")
    private String mensagemErro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_alerta", insertable = false, updatable = false)
    private Alerta alerta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_responsavel", insertable = false, updatable = false)
    private Responsavel responsavel;
}
