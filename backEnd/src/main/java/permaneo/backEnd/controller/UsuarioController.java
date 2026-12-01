package permaneo.backEnd.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import permaneo.backEnd.dto.CadastroUsuarioDTO;
import permaneo.backEnd.dto.UsuarioRespostaDTO;
import permaneo.backEnd.service.UsuarioService;

@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMINISTRADOR')")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> cadastrar(
            @Valid @RequestBody CadastroUsuarioDTO dados) {

        UsuarioRespostaDTO novoUsuario = service.cadastrar(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(novoUsuario);
    }
}
