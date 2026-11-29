# GasPro – Backend

API REST de **GasPro**, una tienda de gas licuado a domicilio (Chillán, Región de Ñuble).
Es el backend de la Evaluación Parcial 3 de DSY1104 y se conecta con el frontend React
del repositorio **GasPro_frontend**.

## Tecnologías

- Java 21 y Spring Boot 4.1
- Spring Web, Spring Data JPA (Hibernate) y Bean Validation
- Spring Security con autenticación **JWT** (access token de 30 min y refresh token de 7 días) y roles
- MySQL 8
- Swagger / OpenAPI (springdoc) para documentar y probar la API
- JUnit 5 y Mockito para las pruebas unitarias
- Maven (incluye Maven Wrapper) y Lombok

## Requisitos

- JDK 21
- MySQL 8 en funcionamiento (puerto 3306)
- No necesitas instalar Maven: el proyecto trae `mvnw`

## Puesta en marcha

### 1. Crear la base de datos

El script `database/gaspro.sql` crea la base `gaspro`, sus 5 tablas (`categoria`, `producto`,
`usuario`, `boleta`, `detalle_boleta`) y carga datos de prueba. Ejecútalo en MySQL Workbench
o desde la consola:

```
mysql -u root -p < database/gaspro.sql
```

### 2. Configurar las credenciales locales

El archivo `src/main/resources/application.properties` activa el perfil `local`. Crea el archivo
`src/main/resources/application-local.properties` (está en `.gitignore`, no se sube al repositorio) con:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gaspro?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago
spring.datasource.username=TU_USUARIO_MYSQL
spring.datasource.password=TU_CLAVE_MYSQL
app.jwt.secret=UNA_CLAVE_SECRETA_DE_AL_MENOS_32_CARACTERES
```

El secreto JWT debe tener 32 caracteres o más.

### 3. Ejecutar

Windows:

```
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080/api/v1`.

## Documentación (Swagger)

Con la aplicación corriendo: **http://localhost:8080/swagger-ui/index.html**

Para probar los endpoints protegidos:

1. Ejecuta `POST /api/v1/auth/login` con un usuario de prueba.
2. Copia el valor de `accessToken` de la respuesta.
3. Pulsa **Authorize** (arriba a la derecha) y pega solo el token, sin la palabra `Bearer`.

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | marcela.fuentes@gmail.com | admin123 |
| Vendedor | pedro.salazar@duoc.cl | vendedor1 |
| Cliente | fer.nunez@gmail.com | cliente1 |

## Roles y permisos

| Acceso | Endpoints |
|---|---|
| Público | `POST /auth/registro`, `POST /auth/login`, `POST /auth/refresh`, consulta de productos y categorías, `POST /boletas` (compra, con o sin sesión) |
| Cualquier usuario con sesión | `GET /auth/me`, `PUT /auth/me`, `GET /boletas/mias` |
| Administrador y Vendedor | `GET /boletas` y `GET /boletas/{id}` (consulta de órdenes) |
| Solo Administrador | CRUD de productos, categorías y usuarios, `GET /productos/criticos`, y la gestión de boletas (cambio de estado y eliminación) |

El rol del usuario (`ADMINISTRADOR`, `VENDEDOR` o `CLIENTE`) viaja dentro del token JWT.
Las peticiones sin token reciben **401** y las que no tienen el permiso necesario reciben **403**.

## Estructura del proyecto

```
src/main/java/cl/gaspro/gaspro_backend
├── config        Seguridad (SecurityConfig) y configuración de Swagger
├── controller    Endpoints REST (/api/v1)
├── dto           Objetos de entrada y salida con validaciones
├── exception     Excepciones de negocio y manejo global de errores
├── model         Entidades JPA
├── repository    Repositorios Spring Data
├── security      Filtro y servicio JWT
└── service       Lógica de negocio
```

## Reglas de negocio destacadas

- El **precio lo calcula el servidor**: el cliente solo envía código y cantidad de cada producto.
- Si el pago es exitoso se descuenta el stock. Si el método de pago es `rechazado`, la boleta queda
  como "Pago fallido" y el stock no cambia.
- Se valida el stock antes de vender: si no alcanza, la compra se rechaza con un mensaje claro.
- El despacho a domicilio exige calle, región y comuna.
- No se puede eliminar un producto que está en una boleta ni una categoría que tiene productos.
- Un administrador no puede eliminarse ni quitarse su propio rol de Administrador.
- Las contraseñas se guardan con BCrypt y nunca se devuelven en las respuestas.

## Pruebas

```
.\mvnw.cmd test
```

Ejecuta 19 pruebas:

- 18 pruebas unitarias con JUnit 5 y Mockito (`UsuarioService` y `BoletaService`), que no usan la base de datos.
- 1 prueba de arranque de la aplicación, que necesita MySQL y el archivo `application-local.properties` configurados.

## Frontend

El cliente React está en el repositorio **GasPro_frontend** y consume esta API con `fetch`.
Por defecto apunta a `http://localhost:8080/api/v1` y el backend acepta peticiones (CORS)
desde `http://localhost:3000` y `http://localhost:5173`.
