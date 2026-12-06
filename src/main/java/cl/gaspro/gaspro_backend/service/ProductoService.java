package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.ProductoRequest;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Categoria;
import cl.gaspro.gaspro_backend.model.Producto;
import cl.gaspro.gaspro_backend.repository.CategoriaRepository;
import cl.gaspro.gaspro_backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }

    public Producto obtenerPorCodigo(String codigo) {
        return productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + codigo));
    }

    public List<Producto> listarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public List<Producto> listarOfertas() {
        return productoRepository.findByDescuentoGreaterThan(0);
    }

    public List<Producto> listarCriticos() {
        return productoRepository.findCriticos();
    }

    @Transactional
    public Producto crear(ProductoRequest datos) {
        if (productoRepository.existsByCodigo(datos.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con ese codigo");
        }
        Producto producto = new Producto();
        copiar(datos, producto);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, ProductoRequest datos) {
        Producto producto = obtener(id);
        boolean cambioCodigo = !producto.getCodigo().equals(datos.codigo());
        if (cambioCodigo && productoRepository.existsByCodigo(datos.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con ese codigo");
        }
        copiar(datos, producto);
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepository.delete(obtener(id));
    }

    // Precio que paga el cliente: precio residencial con el descuento aplicado
    public int precioFinal(Producto producto) {
        int descuento = producto.getDescuento() == null ? 0 : producto.getDescuento();
        return (int) Math.round(producto.getPrecioResidencial() * (100 - descuento) / 100.0);
    }

    private void copiar(ProductoRequest datos, Producto producto) {
        Categoria categoria = categoriaRepository.findById(datos.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Categoria no encontrada: " + datos.categoriaId()));

        producto.setCodigo(datos.codigo());
        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setUnidad(datos.unidad() == null || datos.unidad().isBlank() ? "Unidad" : datos.unidad());
        producto.setPrecioResidencial(datos.precioResidencial());
        producto.setPrecioComercial(datos.precioComercial());
        producto.setStock(datos.stock());
        producto.setStockCritico(datos.stockCritico() == null ? 0 : datos.stockCritico());
        producto.setDescuento(datos.descuento() == null ? 0 : datos.descuento());
        producto.setImagen(datos.imagen());
        producto.setCategoria(categoria);
    }
}