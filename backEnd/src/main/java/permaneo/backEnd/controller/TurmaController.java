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
@RequestMapping("/api/turmas")
@RequiredArgsConstructor
public class TurmaController {
    private final TurmaService service;

    @GetMapping
    public List<TurmaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public TurmaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) { service.excluir(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TurmaSaida criar(@Valid @RequestBody TurmaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public TurmaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody TurmaEntrada dados) {
        return service.atualizar(id, dados);
    }
}
