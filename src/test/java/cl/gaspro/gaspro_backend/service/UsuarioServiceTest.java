package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.PerfilRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioResponse;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Rol;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioRequest solicitud(String clave, Rol rol) {
        return new UsuarioRequest("176543210", "Camila", "Rojas Pino", "camila.rojas@gaspro.cl",
                clave, rol, "Región de Ñuble", "Chillán", "Av. Libertad 100");
    }

    private Usuario usuarioConId(Long id, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setRun("176543210");
        u.setNombre("Camila");
        u.setApellidos("Rojas Pino");
        u.setCorreo("camila.rojas@gaspro.cl");
        u.setClave("HASH_VIEJO");
        u.setRol(rol);
        return u;
    }

    @Test
    @DisplayName("Crear usuario guarda la clave hasheada y el rol indicado")
    void crear_guardaClaveHasheada() {
        when(usuarioRepository.existsByCorreo("camila.rojas@gaspro.cl")).thenReturn(false);
        when(usuarioRepository.existsByRun("176543210")).thenReturn(false);
        when(passwordEncoder.encode("vendedor2")).thenReturn("HASH_NUEVO");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse respuesta = usuarioService.crear(solicitud("vendedor2", Rol.VENDEDOR));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("HASH_NUEVO", captor.getValue().getClave());
        assertEquals(Rol.VENDEDOR, captor.getValue().getRol());
        assertEquals("camila.rojas@gaspro.cl", respuesta.correo());
    }

    @Test
    @DisplayName("Crear usuario con correo repetido lanza excepcion y no guarda")
    void crear_correoDuplicado_lanzaExcepcion() {
        when(usuarioRepository.existsByCorreo("camila.rojas@gaspro.cl")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(solicitud("vendedor2", Rol.VENDEDOR)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear usuario sin clave lanza excepcion")
    void crear_sinClave_lanzaExcepcion() {
        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(solicitud(null, Rol.VENDEDOR)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar sin clave conserva la clave actual")
    void actualizar_sinClave_conservaClaveActual() {
        Usuario existente = usuarioConId(6L, Rol.VENDEDOR);
        Usuario admin = usuarioConId(1L, Rol.ADMINISTRADOR);
        when(usuarioRepository.findById(6L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByCorreo("camila.rojas@gaspro.cl")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByRun("176543210")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        usuarioService.actualizar(6L, solicitud(null, Rol.VENDEDOR), admin);

        assertEquals("HASH_VIEJO", existente.getClave());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    @DisplayName("Un administrador no puede quitarse su propio rol")
    void actualizar_quitarseRolAdmin_lanzaExcepcion() {
        Usuario admin = usuarioConId(1L, Rol.ADMINISTRADOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.actualizar(1L, solicitud(null, Rol.CLIENTE), admin));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar perfil cambia nombre, apellidos y direccion, pero no el rol")
    void actualizarPerfil_cambiaDatosBasicos() {
        Usuario existente = usuarioConId(3L, Rol.CLIENTE);
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        usuarioService.actualizarPerfil(3L,
                new PerfilRequest("Fernanda", "Núñez Soto", "Camino Real 900", null, null));

        assertEquals("Fernanda", existente.getNombre());
        assertEquals("Camino Real 900", existente.getDireccion());
        assertEquals(Rol.CLIENTE, existente.getRol());
    }

    @Test
    @DisplayName("Un administrador no puede eliminarse a si mismo")
    void eliminar_propioUsuario_lanzaExcepcion() {
        Usuario admin = usuarioConId(1L, Rol.ADMINISTRADOR);

        assertThrows(ReglaNegocioException.class, () -> usuarioService.eliminar(1L, admin));
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar un usuario que no existe lanza RecursoNoEncontrado")
    void eliminar_inexistente_lanzaNoEncontrado() {
        Usuario admin = usuarioConId(1L, Rol.ADMINISTRADOR);
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> usuarioService.eliminar(99L, admin));
    }
}