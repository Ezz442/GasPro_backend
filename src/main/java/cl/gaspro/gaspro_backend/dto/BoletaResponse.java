package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Boleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        String codigoOrden,
        LocalDateTime fecha,
        Long usuarioId,
        String clienteNombre,
        String clienteApellidos,
        String clienteCorreo,
        String entrega,
        String calle,
        String departamento,
        String region,
        String comuna,
        String indicaciones,
        String metodoPago,
        String estado,
        Integer total,
        List<DetalleResponse> detalles
) {

    public static BoletaResponse desde(Boleta boleta) {
        return new BoletaResponse(
                boleta.getId(),
                boleta.getCodigoOrden(),
                boleta.getFecha(),
                boleta.getUsuario() == null ? null : boleta.getUsuario().getId(),
                boleta.getClienteNombre(),
                boleta.getClienteApellidos(),
                boleta.getClienteCorreo(),
                boleta.getEntrega(),
                boleta.getCalle(),
                boleta.getDepartamento(),
                boleta.getRegion(),
                boleta.getComuna(),
                boleta.getIndicaciones(),
                boleta.getMetodoPago(),
                boleta.getEstado(),
                boleta.getTotal(),
                boleta.getDetalles().stream().map(DetalleResponse::desde).toList());
    }
}