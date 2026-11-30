package permaneo.backEnd.controller;

import java.util.*;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import permaneo.backEnd.dto.Operacoes.*;
import permaneo.backEnd.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperacoesController {
    private final OperacoesService service;
    private final MotorAlertas motor;

    @PostMapping("/alertas/reprocessar") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reprocessar(@Valid @RequestBody Periodo p) { motor.reprocessar(p.idAluno(),p.inicio(),p.fim()); }

    @PatchMapping("/alertas/{id}/acompanhamento") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void vincular(@PathVariable int id,@Valid @RequestBody Titular dados) { service.vincularAlerta(id,dados.idAcompanhamento()); }

    @PatchMapping("/alertas/{id}/resolver") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resolver(@PathVariable int id) { service.resolver(id); }

    @PatchMapping("/notificacoes/{id}/visualizar") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void visualizar(@PathVariable int id) { service.visualizar(id); }

    @GetMapping("/notificacoes/fila")
    public List<Map<String,Object>> fila(@RequestParam(defaultValue="PENDENTE") String status,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) {
        return service.fila(status,page,size);
    }

    @PatchMapping("/notificacoes/{id}/entrega") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void entrega(@PathVariable int id,@Valid @RequestBody Entrega dados) { service.entrega(id,dados); }

    @PatchMapping("/sincronizacoes/{id}/finalizar") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void finalizar(@PathVariable int id,@Valid @RequestBody Finalizacao dados) { service.finalizar(id,dados); }

    @PatchMapping("/acompanhamentos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void andamento(@PathVariable int id,@Valid @RequestBody Andamento dados) { service.andamento(id,dados); }

    @PostMapping("/acompanhamentos/{id}/intervencoes") @ResponseStatus(HttpStatus.CREATED)
    public void intervir(@PathVariable int id,@Valid @RequestBody Intervencao dados) { service.intervir(id,dados.descricao()); }

    @GetMapping("/acompanhamentos/{id}/intervencoes")
    public List<Map<String,Object>> historico(@PathVariable int id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return service.historico(id,page,size); }
}
