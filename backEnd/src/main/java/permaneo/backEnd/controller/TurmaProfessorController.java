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
@RequestMapping("/api/atribuicoes")
@RequiredArgsConstructor
public class TurmaProfessorController {
    private final TurmaProfessorService service;

    @GetMapping
    public List<TurmaProfessorSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public TurmaProfessorSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TurmaProfessorSaida criar(@Valid @RequestBody TurmaProfessorEntrada dados) {
        return service.criar(dados);
    }
}
