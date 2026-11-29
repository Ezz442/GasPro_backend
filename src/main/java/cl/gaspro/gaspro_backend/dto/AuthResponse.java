package cl.gaspro.gaspro_backend.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo,
        UsuarioResponse usuario
) {
}