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
@RequestMapping("/api/sincronizacoes")
@RequiredArgsConstructor
public class SincronizacaoController {
    private final SincronizacaoService service;

    @GetMapping
    public List<SincronizacaoSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public SincronizacaoSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SincronizacaoSaida criar(@Valid @RequestBody SincronizacaoEntrada dados) {
        return service.criar(dados);
    }
}
