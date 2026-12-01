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
@RequestMapping("/api/responsaveis")
@RequiredArgsConstructor
public class ResponsavelController {
    private final ResponsavelService service;

    @GetMapping
    public List<ResponsavelSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public ResponsavelSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsavelSaida criar(@Valid @RequestBody ResponsavelEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public ResponsavelSaida atualizar(@PathVariable Integer id, @Valid @RequestBody ResponsavelEntrada dados) {
        return service.atualizar(id, dados);
    }
}
