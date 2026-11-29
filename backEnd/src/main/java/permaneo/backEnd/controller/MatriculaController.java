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
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
public class MatriculaController {
    private final MatriculaService service;

    @GetMapping
    public List<MatriculaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public MatriculaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaSaida criar(@Valid @RequestBody MatriculaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public MatriculaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody MatriculaEntrada dados) {
        return service.atualizar(id, dados);
    }
}
