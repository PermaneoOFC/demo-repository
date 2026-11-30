
package permaneo.backEnd.dto;

import java.time.LocalDate;

public class AcompanhamentoRespostaDTO {

    private Integer idAcompanhamento;
    private Integer idInstituicao;
    private Integer idAluno;
    private Integer idResponsavel;
    private Integer criadoPor;
    private String titulo;
    private String descricao;
    private String prioridade;
    private String statusAcompanhamento;
    private LocalDate dataInicio;
    private LocalDate dataEncerramento;

    public AcompanhamentoRespostaDTO(
            Integer idAcompanhamento,
            Integer idInstituicao,
            Integer idAluno,
            Integer idResponsavel,
            Integer criadoPor,
            String titulo,
            String descricao,
            String prioridade,
            String statusAcompanhamento,
            LocalDate dataInicio,
            LocalDate dataEncerramento) {

        this.idAcompanhamento = idAcompanhamento;
        this.idInstituicao = idInstituicao;
        this.idAluno = idAluno;
        this.idResponsavel = idResponsavel;
        this.criadoPor = criadoPor;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.statusAcompanhamento = statusAcompanhamento;
        this.dataInicio = dataInicio;
        this.dataEncerramento = dataEncerramento;
    }

    public Integer getIdAcompanhamento() {
        return idAcompanhamento;
    }

    public Integer getIdInstituicao() {
        return idInstituicao;
    }

    public Integer getIdAluno() {
        return idAluno;
    }

    public Integer getIdResponsavel() {
        return idResponsavel;
    }

    public Integer getCriadoPor() {
        return criadoPor;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public String getStatusAcompanhamento() {
        return statusAcompanhamento;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataEncerramento() {
        return dataEncerramento;
    }
}
