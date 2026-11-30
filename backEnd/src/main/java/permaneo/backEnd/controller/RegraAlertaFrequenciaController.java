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
@RequestMapping("/api/regras-alerta")
@RequiredArgsConstructor
public class RegraAlertaFrequenciaController {
    private final RegraAlertaFrequenciaService service;

    @GetMapping
    public List<RegraAlertaFrequenciaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public RegraAlertaFrequenciaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegraAlertaFrequenciaSaida criar(@Valid @RequestBody RegraAlertaFrequenciaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public RegraAlertaFrequenciaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody RegraAlertaFrequenciaEntrada dados) {
        return service.atualizar(id, dados);
    }
}
