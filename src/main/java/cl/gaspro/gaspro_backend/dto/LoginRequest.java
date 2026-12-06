package cl.gaspro.gaspro_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es valido")
        @Size(max = ReglasUsuario.MAX_CORREO, message = "El correo admite maximo 100 caracteres")
        @Pattern(regexp = ReglasUsuario.CORREO_PERMITIDO, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ReglasUsuario.MENSAJE_CORREO)
        String correo,

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = ReglasUsuario.MIN_CLAVE, max = ReglasUsuario.MAX_CLAVE,
                message = "La clave debe tener entre 4 y 10 caracteres")
        String clave
) {
}
