package permaneo.backEnd.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import permaneo.backEnd.dto.CadastroAcompanhamentoDTO;
import permaneo.backEnd.dto.AcompanhamentoRespostaDTO;
import permaneo.backEnd.model.Acompanhamento;
import permaneo.backEnd.repository.AcompanhamentoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@lombok.RequiredArgsConstructor
@Service
public class AcompanhamentoService {

    private final AcompanhamentoRepository repository;

    private final permaneo.backEnd.repository.ConsultaEscolar consulta;
    private final ValidacaoEscolar validacao;
    private final OperacoesService operacoes;

    // CADASTRAR ACOMPANHAMENTO
    @Transactional
    public AcompanhamentoRespostaDTO cadastrar(
            CadastroAcompanhamentoDTO dados,
            Integer idInstituicao,
            Integer idUsuario) {

        if (dados.getDataInicio() == null) {
            throw new IllegalArgumentException(
                    "A data de início é obrigatória."
            );
        }

        consulta.exigir(permaneo.backEnd.repository.Recurso.ALUNO, permaneo.backEnd.model.Aluno.class, dados.getIdAluno());
        validacao.usuario(dados.getIdResponsavel(),null);
        validarPrioridade(dados.getPrioridade());

        Acompanhamento acompanhamento = new Acompanhamento();

        acompanhamento.setIdInstituicao(idInstituicao);
        acompanhamento.setIdAluno(dados.getIdAluno());
        acompanhamento.setIdResponsavel(dados.getIdResponsavel());
        acompanhamento.setCriadoPor(idUsuario);
        acompanhamento.setTitulo(dados.getTitulo());
        acompanhamento.setDescricao(dados.getDescricao());

        acompanhamento.setPrioridade(
                dados.getPrioridade() == null
                        || dados.getPrioridade().isBlank()
                        ? "NORMAL"
                        : dados.getPrioridade().toUpperCase()
        );

        acompanhamento.setStatusAcompanhamento("ABERTO");
        acompanhamento.setDataInicio(dados.getDataInicio());

        Acompanhamento salvo = repository.saveAndFlush(acompanhamento);
        operacoes.evento(salvo.getIdAcompanhamento(),"Abertura",salvo.getStatusAcompanhamento(),salvo.getPrioridade(),salvo.getIdResponsavel());

        return converterParaDTO(salvo);
    }

    // LISTAR ACOMPANHAMENTOS DA INSTITUIÇÃO
    @Transactional(readOnly = true)
    public List<AcompanhamentoRespostaDTO> listarPorInstituicao(
            Integer idInstituicao) {

        return repository.findByIdInstituicao(idInstituicao)
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    // CONSULTAR HISTÓRICO DE UM ALUNO
    @Transactional(readOnly = true)
    public List<AcompanhamentoRespostaDTO> listarPorAluno(
            Integer idAluno,
            Integer idInstituicao) {

        return repository.findByIdAlunoAndIdInstituicao(
                        idAluno,
                        idInstituicao
                )
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    // BUSCAR ACOMPANHAMENTO PELO ID
    @Transactional(readOnly = true)
    public Optional<AcompanhamentoRespostaDTO> buscarPorId(
            Integer id,
            Integer idInstituicao) {

        return repository.findById(id)
                .filter(a -> a.getIdInstituicao().equals(idInstituicao))
                .map(this::converterParaDTO);
    }

    // ENCERRAR ACOMPANHAMENTO
    @Transactional
    public AcompanhamentoRespostaDTO encerrar(
            Integer id,
            Integer idInstituicao) {

        var atual = consulta.exigir(permaneo.backEnd.repository.Recurso.ACOMPANHAMENTO, Acompanhamento.class,id);
        if (!"ENCERRADO".equals(atual.getStatusAcompanhamento())) {
            operacoes.andamento(id,new permaneo.backEnd.dto.Operacoes.Andamento("ENCERRADO",null,null));
            atual.setStatusAcompanhamento("ENCERRADO");
            atual.setDataEncerramento(LocalDate.now());
        }
        return converterParaDTO(atual);
    }

    public List<AcompanhamentoRespostaDTO> filtrar(java.util.Map<String,String> filtros) {
        return consulta.listar(permaneo.backEnd.repository.Recurso.ACOMPANHAMENTO,Acompanhamento.class,filtros)
                .stream().map(this::converterParaDTO).toList();
    }
    // VALIDAR PRIORIDADE
    private void validarPrioridade(String prioridade) {

        if (prioridade == null || prioridade.isBlank()) {
            return;
        }

        List<String> prioridadesPermitidas = List.of(
                "BAIXA", "NORMAL",
                "MEDIA",
                "ALTA",
                "CRITICA"
        );

        if (!prioridadesPermitidas.contains(
                prioridade.toUpperCase())) {

            throw new IllegalArgumentException(
                    "Prioridade inválida. Utilize NORMAL, MEDIA, ALTA ou CRITICA."
            );
        }
    }

    // CONVERTER ENTIDADE PARA DTO
    private AcompanhamentoRespostaDTO converterParaDTO(
            Acompanhamento acompanhamento) {

        return new AcompanhamentoRespostaDTO(
                acompanhamento.getIdAcompanhamento(),
                acompanhamento.getIdInstituicao(),
                acompanhamento.getIdAluno(),
                acompanhamento.getIdResponsavel(),
                acompanhamento.getCriadoPor(),
                acompanhamento.getTitulo(),
                acompanhamento.getDescricao(),
                acompanhamento.getPrioridade(),
                acompanhamento.getStatusAcompanhamento(),
                acompanhamento.getDataInicio(),
                acompanhamento.getDataEncerramento()
        );
    }
}
