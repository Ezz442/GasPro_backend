package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Usuario;

public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String rol,
        String region,
        String comuna,
        String direccion
) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getRol().name(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getDireccion());
    }
}