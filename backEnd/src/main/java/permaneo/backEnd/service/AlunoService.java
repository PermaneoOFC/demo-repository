package permaneo.backEnd.service;

import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.repository.*;
import permaneo.backEnd.model.*;
import permaneo.backEnd.security.Sessao;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AlunoService {
    private final ConsultaEscolar consulta;
    private final AlunoRepository repository;
    private final ValidacaoEscolar validacao;

    public List<AlunoSaida> listar(Map<String,String> filtros) {
        return consulta.listar(Recurso.ALUNO, Aluno.class, filtros).stream().map(AlunoSaida::de).toList();
    }

    public AlunoSaida buscar(Integer id) {
        return AlunoSaida.de(consulta.exigir(Recurso.ALUNO, Aluno.class, id));
    }

    @Transactional
    public AlunoSaida criar(AlunoEntrada dados) {
        Sessao.gestao();
        validar(dados);
        var registro = new Aluno();
        registro.setIdInstituicao(Sessao.instituicao());
        return gravar(registro, dados);
    }

    @Transactional
    public AlunoSaida atualizar(Integer id, AlunoEntrada dados) {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.ALUNO, Aluno.class, id);
        validar(dados);
        return gravar(registro, dados);
    }

    @Transactional
    public void atualizarFoto(Integer id, MultipartFile arquivo) throws java.io.IOException {
        Sessao.gestao();
        var registro = consulta.exigir(Recurso.ALUNO, Aluno.class, id);
        if (arquivo.isEmpty() || arquivo.getSize() > 1024 * 1024)
            throw new IllegalArgumentException("A foto deve ter até 1 MB.");
        byte[] bytes = arquivo.getBytes();
        String tipo = arquivo.getContentType();
        boolean jpeg = bytes.length > 3 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255;
        boolean png = bytes.length > 8 && bytes[0] == (byte) 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71;
        boolean webp = bytes.length > 12 && new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")
                && new String(bytes, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP");
        if (!(jpeg && "image/jpeg".equals(tipo) || png && "image/png".equals(tipo) || webp && "image/webp".equals(tipo)))
            throw new IllegalArgumentException("Envie uma imagem JPEG, PNG ou WebP válida.");
        registro.setFoto(bytes);
        registro.setFotoTipo(tipo);
        repository.saveAndFlush(registro);
    }

    private void validar(AlunoEntrada dados) {
        validacao.usuario(dados.idUsuario(), "ALUNO");
    }

    private AlunoSaida gravar(Aluno registro, AlunoEntrada dados) {
        registro.setIdUsuario(dados.idUsuario());
        registro.setCodigoExterno(dados.codigoExterno());
        registro.setNome(dados.nome());
        registro.setDataNascimento(dados.dataNascimento());
        registro.setEmail(dados.email());
        registro.setTelefone(dados.telefone());
        registro.setAtivo(Objects.requireNonNullElse(dados.ativo(), true));
        repository.saveAndFlush(registro);
        return AlunoSaida.de(registro);
    }
}
