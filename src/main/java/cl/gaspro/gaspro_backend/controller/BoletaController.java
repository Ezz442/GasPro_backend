package cl.gaspro.gaspro_backend.controller;

import cl.gaspro.gaspro_backend.dto.BoletaResponse;
import cl.gaspro.gaspro_backend.dto.CheckoutRequest;
import cl.gaspro.gaspro_backend.dto.EstadoRequest;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Compras (checkout) y consulta de ordenes")
public class BoletaController {

    private final BoletaService boletaService;

    // usuario es null si la compra es sin sesion iniciada
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una compra (checkout)")
    public BoletaResponse crear(@Valid @RequestBody CheckoutRequest datos,
                                @AuthenticationPrincipal Usuario usuario) {
        return boletaService.crear(datos, usuario);
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas (administrador y vendedor)")
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/mias")
    @Operation(summary = "Listar las boletas del usuario autenticado")
    public List<BoletaResponse> mias(@AuthenticationPrincipal Usuario usuario) {
        return boletaService.listarDeUsuario(usuario.getId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle de una boleta (administrador y vendedor)")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de una boleta (administrador)")
    public BoletaResponse actualizarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest datos) {
        return boletaService.actualizarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una boleta (administrador)")
    public void eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
    }
}