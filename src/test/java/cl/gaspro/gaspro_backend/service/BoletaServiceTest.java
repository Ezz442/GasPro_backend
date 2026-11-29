package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.CheckoutRequest;
import cl.gaspro.gaspro_backend.dto.ItemRequest;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Boleta;
import cl.gaspro.gaspro_backend.model.Producto;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.repository.BoletaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private BoletaService boletaService;

    // ---------- helpers ----------

    private Producto producto(String nombre, int stock) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setStock(stock);
        return p;
    }

    private CheckoutRequest retiro(String metodoPago, List<ItemRequest> items) {
        return new CheckoutRequest("Ana", "Prueba Test", "ana@test.cl", "Retiro en tienda",
                "", "", "", "", "", metodoPago, items);
    }

    private CheckoutRequest despacho(String calle, String region, String comuna, List<ItemRequest> items) {
        return new CheckoutRequest("Ana", "Prueba Test", "ana@test.cl", "Despacho a domicilio",
                calle, "", region, comuna, "", "tarjeta", items);
    }

    // El repositorio falso asigna el id como lo haria la base de datos
    private void simularGuardado() {
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(20260003L);
            return b;
        });
    }

    // ---------- crear: caso feliz ----------

    @Test
    @DisplayName("El total lo calcula el servidor con el precio final de cada producto")
    void crear_calculaTotalYDescuentaStock() {
        Producto cilindro = producto("Cilindro GLP 11 kg", 8);
        Producto manguera = producto("Manguera gas 1.5 m", 5);
        when(productoService.obtenerPorCodigo("CL002")).thenReturn(cilindro);
        when(productoService.obtenerPorCodigo("MG001")).thenReturn(manguera);
        when(productoService.precioFinal(cilindro)).thenReturn(10800);
        when(productoService.precioFinal(manguera)).thenReturn(3990);
        simularGuardado();

        boletaService.crear(retiro("tarjeta",
                List.of(new ItemRequest("CL002", 2), new ItemRequest("MG001", 1))), null);

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(boletaRepository).save(captor.capture());
        Boleta boleta = captor.getValue();

        assertEquals(25590, (int) boleta.getTotal());            // 2 x 10800 + 1 x 3990
        assertEquals("Pagada", boleta.getEstado());
        assertEquals("ORDER20260003", boleta.getCodigoOrden());   // ORDER + id
        assertEquals(2, boleta.getDetalles().size());
        assertEquals(6, (int) cilindro.getStock());               // 8 - 2
        assertEquals(4, (int) manguera.getStock());               // 5 - 1
    }

    @Test
    @DisplayName("Una compra con sesion iniciada queda asociada al usuario")
    void crear_conUsuario_asociaElUsuario() {
        Producto cilindro = producto("Cilindro GLP 11 kg", 8);
        Usuario fernanda = new Usuario();
        fernanda.setId(3L);
        when(productoService.obtenerPorCodigo("CL002")).thenReturn(cilindro);
        when(productoService.precioFinal(cilindro)).thenReturn(10800);
        simularGuardado();

        boletaService.crear(retiro("tarjeta", List.of(new ItemRequest("CL002", 1))), fernanda);

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(boletaRepository).save(captor.capture());
        assertSame(fernanda, captor.getValue().getUsuario());
    }

    @Test
    @DisplayName("Una compra sin sesion queda sin usuario")
    void crear_sinUsuario_dejaUsuarioNulo() {
        Producto cilindro = producto("Cilindro GLP 11 kg", 8);
        when(productoService.obtenerPorCodigo("CL002")).thenReturn(cilindro);
        when(productoService.precioFinal(cilindro)).thenReturn(10800);
        simularGuardado();

        boletaService.crear(retiro("tarjeta", List.of(new ItemRequest("CL002", 1))), null);

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(boletaRepository).save(captor.capture());
        assertNull(captor.getValue().getUsuario());
    }

    // ---------- crear: reglas de negocio ----------

    @Test
    @DisplayName("Pago rechazado: estado 'Pago fallido' y el stock no se descuenta")
    void crear_pagoRechazado_noDescuentaStock() {
        Producto cilindro = producto("Cilindro GLP 11 kg", 8);
        when(productoService.obtenerPorCodigo("CL002")).thenReturn(cilindro);
        when(productoService.precioFinal(cilindro)).thenReturn(10800);
        simularGuardado();

        boletaService.crear(retiro("rechazado", List.of(new ItemRequest("CL002", 2))), null);

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(boletaRepository).save(captor.capture());
        assertEquals("Pago fallido", captor.getValue().getEstado());
        assertEquals(8, (int) cilindro.getStock());               // sin cambios
    }

    @Test
    @DisplayName("Stock insuficiente lanza excepcion y no guarda la boleta")
    void crear_stockInsuficiente_lanzaExcepcion() {
        Producto cilindro = producto("Cilindro GLP 11 kg", 1);
        when(productoService.obtenerPorCodigo("CL002")).thenReturn(cilindro);

        assertThrows(ReglaNegocioException.class,
                () -> boletaService.crear(retiro("tarjeta", List.of(new ItemRequest("CL002", 2))), null));
        verify(boletaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Un producto que no existe propaga RecursoNoEncontrado")
    void crear_productoInexistente_lanzaNoEncontrado() {
        when(productoService.obtenerPorCodigo("XX999"))
                .thenThrow(new RecursoNoEncontradoException("Producto no encontrado: XX999"));

        assertThrows(RecursoNoEncontradoException.class,
                () -> boletaService.crear(retiro("tarjeta", List.of(new ItemRequest("XX999", 1))), null));
        verify(boletaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Despacho a domicilio sin calle lanza excepcion antes de tocar productos")
    void crear_despachoSinCalle_lanzaExcepcion() {
        CheckoutRequest datos = despacho("", "Región de Ñuble", "Chillán",
                List.of(new ItemRequest("CL002", 1)));

        assertThrows(ReglaNegocioException.class, () -> boletaService.crear(datos, null));
        verifyNoInteractions(productoService);
        verify(boletaRepository, never()).save(any());
    }

    // ---------- estado y consulta ----------

    @Test
    @DisplayName("Actualizar el estado lo cambia en la boleta")
    void actualizarEstado_cambiaElEstado() {
        Boleta boleta = new Boleta();
        boleta.setEstado("Pagada");
        when(boletaRepository.findById(20260001L)).thenReturn(Optional.of(boleta));

        boletaService.actualizarEstado(20260001L, "Despachada");

        assertEquals("Despachada", boleta.getEstado());
    }

    @Test
    @DisplayName("Actualizar con un estado vacio lanza excepcion")
    void actualizarEstado_vacio_lanzaExcepcion() {
        assertThrows(ReglaNegocioException.class, () -> boletaService.actualizarEstado(20260001L, " "));
        verifyNoInteractions(boletaRepository);
    }

    @Test
    @DisplayName("Obtener una boleta que no existe lanza RecursoNoEncontrado")
    void obtener_inexistente_lanzaNoEncontrado() {
        when(boletaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> boletaService.obtener(99L));
    }
}