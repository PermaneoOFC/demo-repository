package permaneo.backEnd.controller;

import java.util.*;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import permaneo.backEnd.dto.Operacoes.*;
import permaneo.backEnd.model.Perfil;
import permaneo.backEnd.service.GestaoUsuarios;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class GestaoUsuariosController {
    private final GestaoUsuarios service;
    @GetMapping("/perfis")
    public List<Perfil> perfis(){ return service.perfis(); }
    @GetMapping("/usuarios")
    public List<Map<String,Object>> usuarios(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size){ return service.usuarios(null,page,size); }
    @GetMapping("/usuarios/{id}")
    public Map<String,Object> usuario(@PathVariable int id){ return service.usuario(id); }
    @PostMapping("/usuarios/vinculos") @ResponseStatus(HttpStatus.CREATED)
    public void vincular(@Valid @RequestBody Vinculo dados){ service.vincular(dados); }
    @PatchMapping("/usuarios/{id}/perfil") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void perfil(@PathVariable int id,@Valid @RequestBody PerfilUsuario dados){ service.perfil(id,dados.idPerfil()); }
    @PutMapping("/usuarios/{id}")
    public Map<String,Object> atualizar(@PathVariable int id,@Valid @RequestBody Conta dados) {
        service.atualizar(id,dados);
        return service.usuario(id);
    }
    @PatchMapping("/usuarios/{id}/ativo") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativar(@PathVariable int id,@Valid @RequestBody Ativacao dados){ service.ativacao(id,dados.ativo()); }
}
