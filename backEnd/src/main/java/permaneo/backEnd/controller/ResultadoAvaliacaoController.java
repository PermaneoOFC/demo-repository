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
@RequestMapping("/api/resultados")
@RequiredArgsConstructor
public class ResultadoAvaliacaoController {
    private final ResultadoAvaliacaoService service;

    @GetMapping
    public List<ResultadoAvaliacaoSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public ResultadoAvaliacaoSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResultadoAvaliacaoSaida criar(@Valid @RequestBody ResultadoAvaliacaoEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public ResultadoAvaliacaoSaida atualizar(@PathVariable Integer id, @Valid @RequestBody ResultadoAvaliacaoEntrada dados) {
        return service.atualizar(id, dados);
    }

    @PostMapping("/lote")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ResultadoAvaliacaoSaida> lote(@RequestBody @NotEmpty @Size(max=200) List<@jakarta.validation.constraints.NotNull @Valid ResultadoAvaliacaoEntrada> dados) {
        return service.lote(dados);
    }
}
