package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// En crear la clave es obligatoria; en editar, si viene vacia se conserva la actual
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^[0-9]{7,8}[0-9Kk]$", message = "RUN invalido (sin puntos ni guion)")
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = ReglasUsuario.MAX_NOMBRE, message = "El nombre admite maximo 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = ReglasUsuario.MAX_APELLIDOS, message = "Los apellidos admiten maximo 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es valido")
        @Size(max = ReglasUsuario.MAX_CORREO, message = "El correo admite maximo 100 caracteres")
        @Pattern(regexp = ReglasUsuario.CORREO_PERMITIDO, flags = Pattern.Flag.CASE_INSENSITIVE,
                message = ReglasUsuario.MENSAJE_CORREO)
        String correo,

        @Size(min = ReglasUsuario.MIN_CLAVE, max = ReglasUsuario.MAX_CLAVE,
                message = "La clave debe tener entre 4 y 10 caracteres")
        String clave,

        @NotNull(message = "El tipo de usuario es obligatorio")
        Rol rol,

        String region,
        String comuna,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = ReglasUsuario.MAX_DIRECCION, message = "La direccion admite maximo 300 caracteres")
        String direccion,

        // Opcional
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento
) {}
