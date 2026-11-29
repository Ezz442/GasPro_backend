package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.DetalleBoleta;

public record DetalleResponse(
        String codigo,
        String nombre,
        Integer precioUnitario,
        Integer cantidad,
        Integer subtotal
) {

    public static DetalleResponse desde(DetalleBoleta detalle) {
        return new DetalleResponse(
                detalle.getProducto().getCodigo(),
                detalle.getNombreProducto(),
                detalle.getPrecioUnitario(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario() * detalle.getCantidad());
    }
}