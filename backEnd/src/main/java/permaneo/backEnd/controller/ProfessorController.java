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
@RequestMapping("/api/professores")
@RequiredArgsConstructor
public class ProfessorController {
    private final ProfessorService service;

    @GetMapping
    public List<ProfessorSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public ProfessorSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorSaida criar(@Valid @RequestBody ProfessorEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public ProfessorSaida atualizar(@PathVariable Integer id, @Valid @RequestBody ProfessorEntrada dados) {
        return service.atualizar(id, dados);
    }
}
