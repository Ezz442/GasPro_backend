package cl.gaspro.gaspro_backend.controller;

import cl.gaspro.gaspro_backend.dto.AuthResponse;
import cl.gaspro.gaspro_backend.dto.LoginRequest;
import cl.gaspro.gaspro_backend.dto.PerfilRequest;
import cl.gaspro.gaspro_backend.dto.RefreshRequest;
import cl.gaspro.gaspro_backend.dto.RegistroRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioResponse;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.service.AuthService;
import cl.gaspro.gaspro_backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Registro, login y renovacion de tokens JWT")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente nuevo")
    public AuthResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion: devuelve access token y refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el access token con un refresh token")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest datos) {
        return authService.renovar(datos);
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado")
    public UsuarioResponse me(@AuthenticationPrincipal Usuario usuario) {
        return UsuarioResponse.desde(usuario);
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar el perfil del usuario autenticado")
    public UsuarioResponse actualizarPerfil(@AuthenticationPrincipal Usuario usuario,
                                            @Valid @RequestBody PerfilRequest datos) {
        return usuarioService.actualizarPerfil(usuario.getId(), datos);
    }
}