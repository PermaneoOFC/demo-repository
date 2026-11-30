package permaneo.backEnd.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import permaneo.backEnd.dto.CadastroAcompanhamentoDTO;
import permaneo.backEnd.dto.AcompanhamentoRespostaDTO;
import permaneo.backEnd.security.UsuarioAutenticado;
import permaneo.backEnd.service.AcompanhamentoService;

import java.util.List;

@RestController
@RequestMapping("/api/acompanhamentos")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETOR', 'COORDENADOR')")
public class AcompanhamentoController {

    private final AcompanhamentoService service;

    public AcompanhamentoController(AcompanhamentoService service) {
        this.service = service;
    }

    // CADASTRAR ACOMPANHAMENTO
    @PostMapping
    public ResponseEntity<AcompanhamentoRespostaDTO> cadastrar(
            @Valid @RequestBody CadastroAcompanhamentoDTO dados,
            Authentication authentication) {

        UsuarioAutenticado usuario =
                (UsuarioAutenticado) authentication.getPrincipal();

        AcompanhamentoRespostaDTO resposta = service.cadastrar(
                dados,
                usuario.getIdInstituicao(),
                usuario.getIdUsuario()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @GetMapping
    public List<AcompanhamentoRespostaDTO> listar(@RequestParam java.util.Map<String,String> filtros) {
        return service.filtrar(filtros);
    }

    @GetMapping("/aluno/{idAluno}")
    public List<AcompanhamentoRespostaDTO> listarPorAluno(@PathVariable Integer idAluno,@RequestParam java.util.Map<String,String> filtros) {
        filtros.put("idAluno",idAluno.toString());
        return service.filtrar(filtros);
    }

    // BUSCAR UM ACOMPANHAMENTO ESPECÍFICO
    @GetMapping("/{id}")
    public ResponseEntity<AcompanhamentoRespostaDTO> buscarPorId(
            @PathVariable Integer id,
            Authentication authentication) {

        UsuarioAutenticado usuario =
                (UsuarioAutenticado) authentication.getPrincipal();

        return service.buscarPorId(
                        id,
                        usuario.getIdInstituicao()
                ).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ENCERRAR ACOMPANHAMENTO
    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<AcompanhamentoRespostaDTO> encerrar(
            @PathVariable Integer id,
            Authentication authentication) {

        UsuarioAutenticado usuario =
                (UsuarioAutenticado) authentication.getPrincipal();

        return ResponseEntity.ok(
                service.encerrar(
                        id,
                        usuario.getIdInstituicao()
                )
        );
    }
}
