package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Usuario;

import java.time.LocalDate;

public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String rol,
        String region,
        String comuna,
        String direccion,
        LocalDate fechaNacimiento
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
                usuario.getDireccion(),
                usuario.getFechaNacimiento());
    }
}