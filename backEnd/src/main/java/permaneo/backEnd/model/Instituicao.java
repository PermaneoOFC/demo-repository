package permaneo.backEnd.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "instituicao")
public class Instituicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_instituicao")
    private Integer idInstituicao;

    @Column(name = "nome_instituicao", nullable = false, length = 150)
    private String nomeInstituicao;

    @Column(name = "cnpj_instituicao", nullable = false, unique = true, length = 18)
    private String cnpjInstituicao;

    @Column(name = "email_instituicao", nullable = false, length = 150)
    private String emailInstituicao;

    @Column(name = "telefone_instituicao", nullable = false, length = 20)
    private String telefoneInstituicao;

    @Column(
            name = "data_cadastro_instituicao",
            insertable = false,
            updatable = false
    )
    private LocalDateTime dataCadastroInstituicao;

    // Construtor vazio exigido pelo JPA
    public Instituicao() {
    }

    // Getters e Setters

    public Integer getIdInstituicao() {
        return idInstituicao;
    }

    public void setIdInstituicao(Integer idInstituicao) {
        this.idInstituicao = idInstituicao;
    }

    public String getNomeInstituicao() {
        return nomeInstituicao;
    }

    public void setNomeInstituicao(String nomeInstituicao) {
        this.nomeInstituicao = nomeInstituicao;
    }

    public String getCnpjInstituicao() {
        return cnpjInstituicao;
    }

    public void setCnpjInstituicao(String cnpjInstituicao) {
        this.cnpjInstituicao = cnpjInstituicao;
    }

    public String getEmailInstituicao() {
        return emailInstituicao;
    }

    public void setEmailInstituicao(String emailInstituicao) {
        this.emailInstituicao = emailInstituicao;
    }

    public String getTelefoneInstituicao() {
        return telefoneInstituicao;
    }

    public void setTelefoneInstituicao(String telefoneInstituicao) {
        this.telefoneInstituicao = telefoneInstituicao;
    }

    public LocalDateTime getDataCadastroInstituicao() {
        return dataCadastroInstituicao;
    }

    public void setDataCadastroInstituicao(LocalDateTime dataCadastroInstituicao) {
        this.dataCadastroInstituicao = dataCadastroInstituicao;
    }
}

