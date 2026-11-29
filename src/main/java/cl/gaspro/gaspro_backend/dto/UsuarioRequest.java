package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// En crear la clave es obligatoria; en editar, si viene vacia se conserva la actual
public record UsuarioRequest(
        @NotBlank @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "RUN invalido (sin puntos ni guion)") String run,
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email String correo,
        @Size(min = 6, max = 60) String clave,
        @NotNull Rol rol,
        String region,
        String comuna,
        String direccion
) {}