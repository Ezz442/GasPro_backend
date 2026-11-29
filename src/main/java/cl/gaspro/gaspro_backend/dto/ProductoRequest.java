package cl.gaspro.gaspro_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 10, message = "El codigo admite maximo 10 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre admite maximo 150 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripcion admite maximo 500 caracteres")
        String descripcion,

        @Size(max = 20, message = "La unidad admite maximo 20 caracteres")
        String unidad,

        @NotNull(message = "El precio residencial es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo")
        Integer precioResidencial,

        @NotNull(message = "El precio comercial es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo")
        Integer precioComercial,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @NotNull(message = "El stock critico es obligatorio")
        @Min(value = 0, message = "El stock critico no puede ser negativo")
        Integer stockCritico,

        @Min(value = 0, message = "El descuento minimo es 0")
        @Max(value = 100, message = "El descuento maximo es 100")
        Integer descuento,

        @Size(max = 100)
        String imagen,

        @NotNull(message = "La categoria es obligatoria")
        Long categoriaId
) {
}