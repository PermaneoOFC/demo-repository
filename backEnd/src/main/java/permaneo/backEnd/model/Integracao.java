package permaneo.backEnd.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "integracao")
public class Integracao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_integracao")
    private Integer idIntegracao;

    @Column(name = "id_instituicao", nullable = false)
    private Integer idInstituicao;

    @Column(name = "nome_sistema", nullable = false, length = 150)
    private String nomeSistema;

    @Column(name = "tipo_integracao", nullable = false, length = 50)
    private String tipoIntegracao;

    @Column(name = "endereco_api", length = 255)
    private String enderecoApi;

    @Column(name = "ativa")
    private Boolean ativa = true;

    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_instituicao", insertable = false, updatable = false)
    private Instituicao instituicao;
}
