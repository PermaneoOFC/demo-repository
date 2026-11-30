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
@RequestMapping("/api/integracoes")
@RequiredArgsConstructor
public class IntegracaoController {
    private final IntegracaoService service;

    @GetMapping
    public List<IntegracaoSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public IntegracaoSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IntegracaoSaida criar(@Valid @RequestBody IntegracaoEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public IntegracaoSaida atualizar(@PathVariable Integer id, @Valid @RequestBody IntegracaoEntrada dados) {
        return service.atualizar(id, dados);
    }
}
