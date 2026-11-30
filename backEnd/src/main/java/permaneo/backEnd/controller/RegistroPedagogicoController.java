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
@RequestMapping("/api/registros-pedagogicos")
@RequiredArgsConstructor
public class RegistroPedagogicoController {
    private final RegistroPedagogicoService service;

    @GetMapping
    public List<RegistroPedagogicoSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public RegistroPedagogicoSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroPedagogicoSaida criar(@Valid @RequestBody RegistroPedagogicoEntrada dados) {
        return service.criar(dados);
    }
}
