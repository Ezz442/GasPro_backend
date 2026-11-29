package cl.gaspro.gaspro_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CheckoutRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String clienteNombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        String clienteApellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es valido")
        String clienteCorreo,

        @NotBlank(message = "El tipo de entrega es obligatorio")
        String entrega,

        String calle,
        String departamento,
        String region,
        String comuna,
        String indicaciones,

        @NotBlank(message = "El metodo de pago es obligatorio")
        String metodoPago,

        @NotEmpty(message = "El carrito no puede estar vacio")
        @Valid
        List<ItemRequest> items
) {
}