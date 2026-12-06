package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.AuthResponse;
import cl.gaspro.gaspro_backend.dto.LoginRequest;
import cl.gaspro.gaspro_backend.dto.RefreshRequest;
import cl.gaspro.gaspro_backend.dto.RegistroRequest;
import cl.gaspro.gaspro_backend.dto.UsuarioResponse;
import cl.gaspro.gaspro_backend.exception.CredencialesInvalidasException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Rol;
import cl.gaspro.gaspro_backend.model.Usuario;
import cl.gaspro.gaspro_backend.repository.UsuarioRepository;
import cl.gaspro.gaspro_backend.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String MENSAJE_LOGIN = "Correo o clave incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // El registro publico SIEMPRE crea un CLIENTE, nunca un administrador
    @Transactional
    public AuthResponse registrar(RegistroRequest datos) {
        String run = datos.run().toUpperCase();
        String correo = datos.correo().trim().toLowerCase();

        if (usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Ya existe un usuario con ese RUN");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(datos.nombre());
        usuario.setApellidos(datos.apellidos());
        usuario.setCorreo(correo);
        usuario.setClave(passwordEncoder.encode(datos.clave()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setRegion(datos.region());
        usuario.setComuna(datos.comuna());
        usuario.setDireccion(datos.direccion());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuarioRepository.save(usuario);

        return respuesta(usuario);
    }

    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = usuarioRepository.findByCorreo(datos.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_LOGIN));

        if (!passwordEncoder.matches(datos.clave(), usuario.getClave())) {
            throw new CredencialesInvalidasException(MENSAJE_LOGIN);
        }
        return respuesta(usuario);
    }

    // Renovacion: con un refresh token valido se emiten tokens nuevos
    public AuthResponse renovar(RefreshRequest datos) {
        Claims claims = jwtService.validar(datos.refreshToken(), JwtService.TIPO_REFRESH)
                .orElseThrow(() -> new CredencialesInvalidasException("Refresh token invalido o vencido"));

        Usuario usuario = usuarioRepository.findByCorreo(claims.getSubject())
                .orElseThrow(() -> new CredencialesInvalidasException("Refresh token invalido o vencido"));

        return respuesta(usuario);
    }

    private AuthResponse respuesta(Usuario usuario) {
        return new AuthResponse(
                jwtService.generarAccessToken(usuario),
                jwtService.generarRefreshToken(usuario),
                "Bearer",
                UsuarioResponse.desde(usuario));
    }
}