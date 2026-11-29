
package permaneo.backEnd.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import permaneo.backEnd.dto.LoginDTO;
import permaneo.backEnd.dto.LoginRespostaDTO;
import permaneo.backEnd.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespostaDTO> login(
            @Valid @RequestBody LoginDTO dados) {

        LoginRespostaDTO resposta = authService.login(dados);

        return ResponseEntity.ok(resposta);
    }
}
