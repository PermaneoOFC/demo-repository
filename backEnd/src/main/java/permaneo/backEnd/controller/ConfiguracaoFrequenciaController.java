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
@RequestMapping("/api/configuracoes-frequencia")
@RequiredArgsConstructor
public class ConfiguracaoFrequenciaController {
    private final ConfiguracaoFrequenciaService service;

    @GetMapping
    public List<ConfiguracaoFrequenciaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public ConfiguracaoFrequenciaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConfiguracaoFrequenciaSaida criar(@Valid @RequestBody ConfiguracaoFrequenciaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public ConfiguracaoFrequenciaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody ConfiguracaoFrequenciaEntrada dados) {
        return service.atualizar(id, dados);
    }
}
