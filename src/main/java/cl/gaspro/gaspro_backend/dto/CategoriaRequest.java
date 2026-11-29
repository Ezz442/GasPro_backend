package cl.gaspro.gaspro_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite maximo 100 caracteres")
        String nombre,

        @Size(max = 255, message = "La descripcion admite maximo 255 caracteres")
        String descripcion,

        @Size(max = 10, message = "El icono admite maximo 10 caracteres")
        String icono
) {
}
