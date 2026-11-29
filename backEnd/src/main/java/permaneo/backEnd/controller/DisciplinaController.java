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
@RequestMapping("/api/disciplinas")
@RequiredArgsConstructor
public class DisciplinaController {
    private final DisciplinaService service;

    @GetMapping
    public List<DisciplinaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public DisciplinaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) { service.excluir(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaSaida criar(@Valid @RequestBody DisciplinaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public DisciplinaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody DisciplinaEntrada dados) {
        return service.atualizar(id, dados);
    }
}
