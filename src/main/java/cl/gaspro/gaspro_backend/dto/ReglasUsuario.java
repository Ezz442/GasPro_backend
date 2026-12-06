package cl.gaspro.gaspro_backend.dto;

// Reglas de usuario del Anexo 1 compartidas por los DTO (registro, login, usuarios y perfil)
public final class ReglasUsuario {

    private ReglasUsuario() {
    }

    // Solo correos @duoc.cl, @profesor.duoc.cl y @gmail.com
    public static final String CORREO_PERMITIDO =
            "^[A-Za-z0-9._%+-]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";
    public static final String MENSAJE_CORREO =
            "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com";

    public static final int MAX_CORREO = 100;
    public static final int MAX_NOMBRE = 50;
    public static final int MAX_APELLIDOS = 100;
    public static final int MAX_DIRECCION = 300;
    public static final int MIN_CLAVE = 4;
    public static final int MAX_CLAVE = 10;
}
