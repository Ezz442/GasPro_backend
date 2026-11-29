package cl.gaspro.gaspro_backend.controller;

import cl.gaspro.gaspro_backend.dto.ProductoRequest;
import cl.gaspro.gaspro_backend.model.Producto;
import cl.gaspro.gaspro_backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestion del catalogo de productos")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar productos (opcionalmente filtrados por categoria)")
    public List<Producto> listar(@RequestParam(required = false) Long categoriaId) {
        return categoriaId == null
                ? productoService.listar()
                : productoService.listarPorCategoria(categoriaId);
    }

    @GetMapping("/ofertas")
    @Operation(summary = "Listar productos en oferta (con descuento)")
    public List<Producto> ofertas() {
        return productoService.listarOfertas();
    }

    @GetMapping("/criticos")
    @Operation(summary = "Listar productos con stock critico")
    public List<Producto> criticos() {
        return productoService.listarCriticos();
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener un producto por su codigo (ej: CL001)")
    public Producto porCodigo(@PathVariable String codigo) {
        return productoService.obtenerPorCodigo(codigo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto por id")
    public Producto obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un producto")
    public Producto crear(@Valid @RequestBody ProductoRequest datos) {
        return productoService.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return productoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un producto")
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}