package permaneo.backEnd.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import permaneo.backEnd.dto.*;
import permaneo.backEnd.service.*;
import permaneo.backEnd.model.Aluno;
import permaneo.backEnd.repository.*;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {
    private final AlunoService service;
    private final ConsultaEscolar consulta;

    @GetMapping
    public List<AlunoSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public AlunoSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoSaida criar(@Valid @RequestBody AlunoEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public AlunoSaida atualizar(@PathVariable Integer id, @Valid @RequestBody AlunoEntrada dados) {
        return service.atualizar(id, dados);
    }

    @PutMapping(path="/{id}/foto", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void foto(@PathVariable Integer id, @RequestPart("foto") MultipartFile arquivo) throws java.io.IOException {
        service.atualizarFoto(id, arquivo);
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable Integer id) {
        var aluno = consulta.exigir(Recurso.ALUNO, Aluno.class, id);
        if (aluno.getFoto() == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.parseMediaType(aluno.getFotoTipo())).body(aluno.getFoto());
    }
}
