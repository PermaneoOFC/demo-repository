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

@RestController
@RequestMapping("/api/alunos-responsaveis")
@RequiredArgsConstructor
public class AlunoResponsavelController {
    private final AlunoResponsavelService service;

    @GetMapping
    public List<AlunoResponsavelSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public AlunoResponsavelSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResponsavelSaida criar(@Valid @RequestBody AlunoResponsavelEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public AlunoResponsavelSaida atualizar(@PathVariable Integer id, @Valid @RequestBody AlunoResponsavelEntrada dados) {
        return service.atualizar(id, dados);
    }
}
