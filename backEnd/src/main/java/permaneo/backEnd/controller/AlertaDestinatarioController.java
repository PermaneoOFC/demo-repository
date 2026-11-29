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
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
public class AlertaDestinatarioController {
    private final AlertaDestinatarioService service;

    @GetMapping
    public List<AlertaDestinatarioSaida> listar(@RequestParam Map<String,String> filtros) {
        return service.listar(filtros);
    }

    @GetMapping("/{id}")
    public AlertaDestinatarioSaida buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }
}
