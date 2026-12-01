package permaneo.backEnd.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;
import permaneo.backEnd.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RelatoriosController {
    private final RelatoriosService service;
    private final PortalService portal;

    @GetMapping("/relatorios/frequencia")
    public Map<String,Object> frequencia(@RequestParam(required=false) Integer idAluno,@RequestParam(required=false) Integer idTurma,
            @RequestParam(required=false) Integer idDisciplina,@RequestParam(required=false) LocalDate inicio,@RequestParam(required=false) LocalDate fim) {
        return service.frequencia(idAluno,idTurma,idDisciplina,inicio,fim);
    }
    @GetMapping("/relatorios/desempenho")
    public List<Map<String,Object>> medias(@RequestParam(required=false) Integer idAluno,@RequestParam(required=false) Integer idTurma,
            @RequestParam(required=false) Integer idDisciplina,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) {
        return service.medias(idAluno,idTurma,idDisciplina,page,size);
    }
    @GetMapping("/dashboard/direcao")
    public Map<String,Object> direcao(@RequestParam(required=false) LocalDate inicio,@RequestParam(required=false) LocalDate fim,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return service.direcao(inicio,fim,page,size); }
    @GetMapping("/turmas/{id}/carometro")
    public List<Map<String,Object>> carometro(@PathVariable int id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) {
        return service.carometro(id,page,size);
    }
    @GetMapping("/dashboard/professor")
    public Map<String,Object> professor(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return portal.professor(page,size); }
    @GetMapping("/portal/estudante")
    public Map<String,Object> estudante(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return portal.estudante(page,size); }
}
