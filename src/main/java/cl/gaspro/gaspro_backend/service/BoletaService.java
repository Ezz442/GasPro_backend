package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.BoletaResponse;
import cl.gaspro.gaspro_backend.dto.CheckoutRequest;
import cl.gaspro.gaspro_backend.dto.ItemRequest;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Boleta;
import cl.gaspro.gaspro_backend.model.DetalleBoleta;
import cl.gaspro.gaspro_backend.model.Producto;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.repository.BoletaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private static final String DESPACHO = "Despacho a domicilio";

    private final BoletaRepository boletaRepository;
    private final ProductoService productoService;

    // usuario puede ser null: compra sin sesion iniciada
    @Transactional
    public BoletaResponse crear(CheckoutRequest datos, Usuario usuario) {
        validarEntrega(datos);

        boolean pagoExitoso = !"rechazado".equalsIgnoreCase(datos.metodoPago());

        Boleta boleta = new Boleta();
        // Codigo temporal: el definitivo (ORDER + id) se asigna al conocer el id
        boleta.setCodigoOrden("TMP" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        boleta.setFecha(LocalDateTime.now());
        boleta.setUsuario(usuario);
        boleta.setClienteNombre(datos.clienteNombre());
        boleta.setClienteApellidos(datos.clienteApellidos());
        boleta.setClienteCorreo(datos.clienteCorreo());
        boleta.setEntrega(datos.entrega());
        boleta.setCalle(datos.calle());
        boleta.setDepartamento(datos.departamento());
        boleta.setRegion(datos.region());
        boleta.setComuna(datos.comuna());
        boleta.setIndicaciones(datos.indicaciones());
        boleta.setMetodoPago(datos.metodoPago());
        boleta.setEstado(pagoExitoso ? "Pagada" : "Pago fallido");

        int total = 0;
        for (ItemRequest item : datos.items()) {
            Producto producto = productoService.obtenerPorCodigo(item.codigo());

            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Stock insuficiente para " + producto.getNombre()
                        + " (disponible: " + producto.getStock() + ")");
            }

            // El precio lo decide el servidor, no el cliente
            int precio = productoService.precioFinal(producto);

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(precio);
            detalle.setCantidad(item.cantidad());
            boleta.getDetalles().add(detalle);

            total += precio * item.cantidad();

            // Solo se descuenta stock si el pago fue exitoso
            if (pagoExitoso) {
                producto.setStock(producto.getStock() - item.cantidad());
            }
        }
        boleta.setTotal(total);

        Boleta guardada = boletaRepository.save(boleta);
        guardada.setCodigoOrden("ORDER" + guardada.getId());
        return BoletaResponse.desde(guardada);
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByFechaDesc().stream()
                .map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarDeUsuario(Long usuarioId) {
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        return BoletaResponse.desde(buscar(id));
    }

    @Transactional
    public BoletaResponse actualizarEstado(Long id, String estado) {
        if (estado == null || estado.isBlank()) {
            throw new ReglaNegocioException("El estado es obligatorio");
        }
        Boleta boleta = buscar(id);
        boleta.setEstado(estado);
        return BoletaResponse.desde(boleta);
    }

    @Transactional
    public void eliminar(Long id) {
        boletaRepository.delete(buscar(id));
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }

    private void validarEntrega(CheckoutRequest datos) {
        if (DESPACHO.equals(datos.entrega())) {
            boolean falta = vacio(datos.calle()) || vacio(datos.region()) || vacio(datos.comuna());
            if (falta) {
                throw new ReglaNegocioException(
                        "Para despacho a domicilio debes indicar calle, region y comuna");
            }
        }
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}