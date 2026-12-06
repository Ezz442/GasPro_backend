package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.PerfilRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioResponse;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Rol;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw new ReglaNegocioException("La clave es obligatoria");
        }
        if (usuarioRepository.existsByCorreo(datos.correo())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        if (usuarioRepository.existsByRun(datos.run())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese RUN");
        }
        Usuario usuario = new Usuario();
        copiarDatos(usuario, datos);
        usuario.setClave(passwordEncoder.encode(datos.clave()));
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos, Usuario actual) {
        Usuario usuario = buscar(id);

        // Evita quedarse sin administradores por error
        if (usuario.getId().equals(actual.getId()) && datos.rol() != Rol.ADMINISTRADOR) {
            throw new ReglaNegocioException("No puedes quitarte tu propio rol de Administrador");
        }
        usuarioRepository.findByCorreo(datos.correo())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con ese correo");
                });
        usuarioRepository.findByRun(datos.run())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con ese RUN");
                });

        copiarDatos(usuario, datos);
        if (datos.clave() != null && !datos.clave().isBlank()) {
            usuario.setClave(passwordEncoder.encode(datos.clave()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    // El propio usuario edita su perfil: solo nombre, apellidos, direccion y (opcional) region/comuna
    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilRequest datos) {
        Usuario usuario = buscar(id);
        usuario.setNombre(datos.nombre());
        usuario.setApellidos(datos.apellidos());
        usuario.setDireccion(datos.direccion());
        if (datos.region() != null && !datos.region().isBlank()) {
            usuario.setRegion(datos.region());
        }
        if (datos.comuna() != null && !datos.comuna().isBlank()) {
            usuario.setComuna(datos.comuna());
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id, Usuario actual) {
        if (actual.getId().equals(id)) {
            throw new ReglaNegocioException("No puedes eliminar tu propio usuario");
        }
        usuarioRepository.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private void copiarDatos(Usuario usuario, UsuarioRequest datos) {
        usuario.setRun(datos.run());
        usuario.setNombre(datos.nombre());
        usuario.setApellidos(datos.apellidos());
        usuario.setCorreo(datos.correo());
        usuario.setRol(datos.rol());
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
    }
}