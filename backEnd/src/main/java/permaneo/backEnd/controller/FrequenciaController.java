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
@RequestMapping("/api/frequencias")
@RequiredArgsConstructor
public class FrequenciaController {
    private final FrequenciaService service;

    @GetMapping
    public List<FrequenciaSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public FrequenciaSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @GetMapping("/matricula/{id}")
    public List<FrequenciaSaida> porMatricula(@PathVariable Integer id, @RequestParam Map<String,String> filtros) {
        filtros.put("idMatricula", id.toString());
        return service.listar(filtros);
    }

    @GetMapping("/aula/{id}")
    public List<FrequenciaSaida> porAula(@PathVariable Integer id, @RequestParam Map<String,String> filtros) {
        filtros.put("idAula", id.toString());
        return service.listar(filtros);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FrequenciaSaida criar(@Valid @RequestBody FrequenciaEntrada dados) {
        return service.criar(dados);
    }

    @PutMapping("/{id}")
    public FrequenciaSaida atualizar(@PathVariable Integer id, @Valid @RequestBody FrequenciaEntrada dados) {
        return service.atualizar(id, dados);
    }

    @PostMapping("/lote")
    @ResponseStatus(HttpStatus.CREATED)
    public List<FrequenciaSaida> lote(@RequestBody @NotEmpty @Size(max=200) List<@jakarta.validation.constraints.NotNull @Valid FrequenciaEntrada> dados) {
        return service.lote(dados);
    }
}
