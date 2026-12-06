package cl.gaspro.gaspro_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que un usuario puede cambiar de su propio perfil (no cambia rol, correo ni RUN)
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = ReglasUsuario.MAX_NOMBRE, message = "El nombre admite maximo 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = ReglasUsuario.MAX_APELLIDOS, message = "Los apellidos admiten maximo 100 caracteres")
        String apellidos,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = ReglasUsuario.MAX_DIRECCION, message = "La direccion admite maximo 300 caracteres")
        String direccion,

        String region,
        String comuna
) {}
