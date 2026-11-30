package permaneo.backEnd.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import permaneo.backEnd.model.Instituicao;
import permaneo.backEnd.service.InstituicaoService;

import java.util.List;

@RestController
@RequestMapping("/api/instituicoes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class InstituicaoController {

    private final InstituicaoService service;

    public InstituicaoController(InstituicaoService service) {
        this.service = service;
    }

    // Listar todas as instituições
    @GetMapping
    public ResponseEntity<List<Instituicao>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    // Buscar instituição por ID
    @GetMapping("/{id}")
    public ResponseEntity<Instituicao> buscarPorId(
            @PathVariable Integer id) {

        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cadastrar instituição
    @PostMapping
    public ResponseEntity<Instituicao> cadastrar(
            @jakarta.validation.Valid @RequestBody permaneo.backEnd.dto.Operacoes.InstituicaoEntrada instituicao) {

        Instituicao novaInstituicao = service.salvar(null, instituicao);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(novaInstituicao);
    }

    // Atualizar instituição
    @PutMapping("/{id}")
    public ResponseEntity<Instituicao> atualizar(
            @PathVariable Integer id,
            @jakarta.validation.Valid @RequestBody permaneo.backEnd.dto.Operacoes.InstituicaoEntrada instituicao) {

        if (service.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        

        Instituicao atualizada = service.salvar(id,instituicao);

        return ResponseEntity.ok(atualizada);
    }

    // Excluir instituição
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {

        if (service.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
