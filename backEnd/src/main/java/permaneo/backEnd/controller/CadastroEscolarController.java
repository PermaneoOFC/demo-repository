package permaneo.backEnd.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import permaneo.backEnd.dto.CadastroAlunoEntrada;
import permaneo.backEnd.dto.MatriculaSaida;
import permaneo.backEnd.service.CadastroEscolarService;

@RestController
@RequestMapping("/api/cadastros")
@RequiredArgsConstructor
public class CadastroEscolarController {
    private final CadastroEscolarService service;

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaSaida criar(@Valid @RequestBody CadastroAlunoEntrada dados) {
        return service.cadastrar(dados);
    }
}
