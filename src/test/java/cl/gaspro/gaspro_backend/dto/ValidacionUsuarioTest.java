package cl.gaspro.gaspro_backend.dto;

import cl.gaspro.gaspro_backend.model.Rol;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Prueba las reglas del Anexo 1 que se validan en la API (sin levantar Spring)
class ValidacionUsuarioTest {

    private static ValidatorFactory fabrica;
    private static Validator validator;

    @BeforeAll
    static void crearValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validator = fabrica.getValidator();
    }

    @AfterAll
    static void cerrarValidador() {
        fabrica.close();
    }

    private RegistroRequest registro(String correo, String clave, String nombre, LocalDate nacimiento) {
        return new RegistroRequest("191234561", nombre, "Soto Pérez", correo, clave,
                "Región de Ñuble", "Chillán", "Av. Libertad 123", nacimiento);
    }

    private boolean tieneErrorEn(Set<? extends ConstraintViolation<?>> errores, String campo) {
        return errores.stream().anyMatch(v -> v.getPropertyPath().toString().equals(campo));
    }

    @Test
    @DisplayName("Registro valido con correo permitido y sin fecha de nacimiento (es opcional)")
    void registro_valido() {
        assertTrue(validator.validate(registro("ana@gmail.com", "clave1", "Ana", null)).isEmpty());
        assertTrue(validator.validate(registro("ana@duoc.cl", "1234", "Ana", null)).isEmpty());
        assertTrue(validator.validate(registro("ana@profesor.duoc.cl", "abcdefghij", "Ana", null)).isEmpty());
    }

    @Test
    @DisplayName("Registro rechaza correos de dominios no permitidos")
    void registro_dominioNoPermitido() {
        assertTrue(tieneErrorEn(validator.validate(registro("ana@hotmail.com", "clave1", "Ana", null)), "correo"));
        assertTrue(tieneErrorEn(validator.validate(registro("ana@duoc.com", "clave1", "Ana", null)), "correo"));
    }

    @Test
    @DisplayName("La clave debe tener entre 4 y 10 caracteres")
    void registro_largoClave() {
        assertTrue(tieneErrorEn(validator.validate(registro("ana@gmail.com", "123", "Ana", null)), "clave"));
        assertTrue(tieneErrorEn(validator.validate(registro("ana@gmail.com", "12345678901", "Ana", null)), "clave"));
    }

    @Test
    @DisplayName("Nombre admite maximo 50 caracteres")
    void registro_nombreLargo() {
        assertTrue(tieneErrorEn(validator.validate(registro("ana@gmail.com", "clave1", "A".repeat(51), null)), "nombre"));
    }

    @Test
    @DisplayName("La fecha de nacimiento no puede ser futura")
    void registro_fechaFutura() {
        LocalDate manana = LocalDate.now().plusDays(1);
        assertTrue(tieneErrorEn(validator.validate(registro("ana@gmail.com", "clave1", "Ana", manana)), "fechaNacimiento"));
    }

    @Test
    @DisplayName("Usuario del admin: direccion maxima de 300 caracteres y correo permitido")
    void usuario_direccionYCorreo() {
        UsuarioRequest largo = new UsuarioRequest("191234561", "Ana", "Soto", "ana@gmail.com", "clave1",
                Rol.CLIENTE, null, null, "x".repeat(301), null);
        assertTrue(tieneErrorEn(validator.validate(largo), "direccion"));

        UsuarioRequest otroDominio = new UsuarioRequest("191234561", "Ana", "Soto", "ana@yahoo.com", "clave1",
                Rol.CLIENTE, null, null, "Av. Libertad 123", null);
        assertTrue(tieneErrorEn(validator.validate(otroDominio), "correo"));
    }

    @Test
    @DisplayName("Login: clave de 4 a 10 caracteres y correo permitido")
    void login_reglas() {
        assertTrue(validator.validate(new LoginRequest("marcela.fuentes@gmail.com", "admin123")).isEmpty());
        assertTrue(tieneErrorEn(validator.validate(new LoginRequest("marcela.fuentes@gmail.com", "abc")), "clave"));
        assertTrue(tieneErrorEn(validator.validate(new LoginRequest("ana@hotmail.com", "admin123")), "correo"));
    }
}
