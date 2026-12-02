
# Investigación 02 — Autenticación y seguridad

**Proyecto:** SyD Wear — Versión 1

**Módulo:** Programación Web Avanzada — 2º DAW

**Integrantes:** Samuel Chillón Martínez y Diego García Escobedo

## 1. Introducción

En SyD Wear hemos utilizado Spring Security para controlar el acceso a nuestra API REST.

La aplicación permite que cualquier persona consulte los productos y categorías, pero exige autenticación para gestionar el carrito, los pedidos y el perfil de usuario.

También hemos diferenciado dos roles: CLIENTE y ADMIN. Los administradores pueden realizar operaciones de gestión que los clientes no tienen permitidas.

## 2. Configuración de seguridad y permisos

La clase `SeguridadConfig.java` establece qué rutas son públicas y cuáles están protegidas.

Hemos configurado las siguientes reglas:

- `/api/auth/**`: permite registrarse e iniciar sesión sin estar autenticado.
- `/api/admin/**`: requiere tener el rol ADMIN.
- Las peticiones GET del catálogo de productos y categorías son públicas.
- El resto de peticiones requieren autenticación.

Con estas reglas evitamos que un cliente pueda realizar operaciones reservadas a un administrador.

### Evidencia 1. Rutas públicas y protegidas

En la siguiente captura podemos ver cómo se configuran los permisos mediante `authorizeHttpRequests`, `permitAll`, `hasRole` y `authenticated`.

![Configuración de rutas públicas y protegidas](capturas/investigacion_02/01_configuracion_seguridad_rutas.png)


## 3. Autenticación mediante JWT

En SyD Wear hemos utilizado tokens JWT para identificar a los usuarios cuando acceden a las rutas protegidas.

En la clase `SeguridadConfig.java` hemos establecido una política `STATELESS`. Esto significa que el servidor no guarda una sesión HTTP para recordar qué usuario ha iniciado sesión.

Por ello, el cliente debe enviar su token JWT en cada petición que necesite autenticación.

También hemos desactivado CSRF, ya que nuestra API utiliza tokens JWT enviados en la cabecera de autorización en lugar de depender de una sesión iniciada mediante cookies.

### Evidencia 2. Configuración de sesiones STATELESS

En esta captura se muestra cómo desactivamos CSRF y configuramos `SessionCreationPolicy.STATELESS` para no mantener sesiones HTTP de autenticación.

![Configuración de sesiones STATELESS](capturas/investigacion_02/02_sesiones_stateless.png)

## 4. Filtro de autenticación JWT

Para comprobar los tokens recibidos hemos incorporado la clase `JwtFiltro.java`.

En `SeguridadConfig.java` utilizamos `addFilterBefore()` para ejecutar nuestro filtro JWT antes de `UsernamePasswordAuthenticationFilter`.

De esta forma, podemos procesar la autenticación del usuario antes de que Spring Security compruebe si tiene permiso para acceder a la ruta solicitada.

### Evidencia 3. Incorporación del filtro JWT

En esta captura se observa cómo añadimos `JwtFiltro` a la cadena de filtros de Spring Security.

![Incorporación del filtro JWT](capturas/investigacion_02/03_filtro_jwt.png)

## 5. Control de errores de seguridad

Hemos configurado dos respuestas diferentes cuando una petición no cumple los requisitos de seguridad.

- **401 Unauthorized:** el usuario no está autenticado correctamente.
- **403 Forbidden:** el usuario está autenticado, pero no dispone de los permisos necesarios.

Para ello utilizamos `authenticationEntryPoint` y `accessDeniedHandler` en la configuración de Spring Security.

### Evidencia 4. Errores 401 y 403

En esta captura mostramos cómo configuramos las respuestas HTTP para los problemas de autenticación y autorización.

![Errores de autenticación y autorización](capturas/investigacion_02/04_errores_seguridad.png)


## 6. Funcionamiento interno del filtro JWT

La clase `JwtFiltro.java` extiende `OncePerRequestFilter` y se encarga de procesar la autenticación JWT en las peticiones.

### 6.1. Lectura del token

Primero obtenemos la cabecera `Authorization` de la petición HTTP.

Comprobamos si existe y si comienza por `Bearer `. Si no contiene un token con ese formato, dejamos continuar la petición para que Spring Security decida si necesita autenticación.

Cuando existe la cabecera Bearer, extraemos el token utilizando `substring(7)`.

### Evidencia 5. Obtención del token

En esta captura se muestra cómo leemos la cabecera Authorization y extraemos el JWT.

![Lectura del token JWT](capturas/investigacion_02/05_jwt_filtro_cabecera.png)

### 6.2. Identificación del usuario y sus permisos

Utilizamos `jwtService.obtenerEmail(token)` para comprobar el token y recuperar el correo electrónico del usuario.

Después buscamos ese correo entre los usuarios almacenados en memoria.

Cuando encontramos al usuario, obtenemos su rol y lo convertimos en una autoridad de Spring Security utilizando el prefijo `ROLE_`.

Con `UsernamePasswordAuthenticationToken` creamos el objeto de autenticación y lo guardamos en `SecurityContextHolder`.

De esta forma, Spring Security puede comprobar los permisos del usuario al acceder a las rutas protegidas.

### Evidencia 6. Autenticación del usuario

La siguiente captura muestra cómo buscamos al usuario, obtenemos su rol y establecemos la autenticación.

![Identificación y permisos del usuario](capturas/investigacion_02/06_jwt_filtro_autenticacion.png)

### 6.3. Control de tokens incorrectos o caducados

Si la validación del token produce una excepción `JwtException` o `IllegalArgumentException`, respondemos con un error HTTP 401.

En ese caso, el filtro termina y la petición no continúa hacia el controlador.

### Evidencia 7. Error de autenticación JWT

Esta captura muestra cómo controlamos los tokens incorrectos o caducados.

![Control de errores del token JWT](capturas/investigacion_02/07_jwt_filtro_errores.png)


## 7. Generación y validación de tokens JWT

En SyD Wear utilizamos la clase `JwtService.java` para generar y comprobar los tokens JWT.

Esta clase utiliza la biblioteca JJWT y una clave secreta que se obtiene de las variables de entorno.

### 7.1. Configuración de la clave secreta

Al iniciar la aplicación, obtenemos la variable `SYD_JWT_SECRET` mediante `System.getenv()`.

Si la variable no existe o está vacía, lanzamos una excepción para impedir que la aplicación se inicie sin una clave configurada.

Después convertimos la clave de Base64 a bytes y creamos una clave HMAC mediante `Keys.hmacShaKeyFor()`.

De esta forma evitamos escribir la clave secreta directamente en el código fuente o guardarla en GitHub.

### Evidencia 8. Configuración de la clave JWT

En esta captura mostramos cómo obtenemos la clave secreta desde las variables de entorno.

![Configuración de la clave JWT](capturas/investigacion_02/08_jwt_clave_secreta.png)

### 7.2. Generación de tokens

Cuando un usuario inicia sesión correctamente, utilizamos el método `generarToken()` para crear su token JWT.

El token contiene:

- El correo electrónico del usuario como identificador (`subject`).
- La fecha de creación (`issuedAt`).
- La fecha de caducidad (`expiration`).
- Una firma criptográfica generada con nuestra clave secreta.

Hemos establecido una duración de una hora mediante `3600000` milisegundos.

Finalmente, utilizamos `signWith()` para firmar el token y `compact()` para obtenerlo como una cadena de texto.

### Evidencia 9. Generación de un token JWT

En esta captura se muestra cómo creamos el token y establecemos su duración.

![Generación del token JWT](capturas/investigacion_02/09_jwt_generar_token.png)

### 7.3. Validación de tokens

Cuando recibimos un token en una petición protegida, utilizamos el método `obtenerEmail()` para comprobarlo.

Mediante `verifyWith()` indicamos la clave que permite verificar su firma.

Después utilizamos `parseSignedClaims()` para procesar el token firmado y comprobar su validez, incluida su caducidad.

Si el token es válido, obtenemos el correo electrónico mediante `getSubject()`.

Este correo se utiliza posteriormente en `JwtFiltro.java` para localizar al usuario y asignarle sus permisos.

### Evidencia 10. Validación de tokens JWT

En esta captura mostramos cómo verificamos el token y recuperamos el correo electrónico del usuario.

![Validación del token JWT](capturas/investigacion_02/10_jwt_validar_token.png)


## 8. Registro de usuarios y protección de contraseñas

En SyD Wear utilizamos la clase `UsuarioService.java` para registrar nuevos usuarios y comprobar sus credenciales cuando inician sesión.

Para proteger las contraseñas hemos utilizado `BCryptPasswordEncoder`, que permite generar hashes y comprobar posteriormente las contraseñas sin almacenarlas en texto plano.

### 8.1. Validación de los datos de registro

Cuando un usuario se registra, comprobamos que los campos obligatorios no estén vacíos: correo electrónico, nombre y contraseña.

También recorremos los usuarios existentes para comprobar que el correo no esté registrado previamente.

Si faltan datos, devolvemos un error HTTP 400. Si el correo ya existe, devolvemos un error HTTP 409.

### Evidencia 11. Validaciones del registro

En esta captura mostramos las comprobaciones realizadas antes de registrar un nuevo usuario.

![Validaciones de registro](capturas/investigacion_02/11_registro_validaciones.png)

### 8.2. Creación del usuario y BCrypt

Cuando los datos son correctos, creamos un nuevo usuario y le asignamos automáticamente el rol `CLIENTE`.

Antes de guardar su contraseña, utilizamos `passwordEncoder.encode()` para generar un hash mediante BCrypt.

El usuario se almacena en memoria y devolvemos un `UsuarioDto` que no incluye la contraseña.

### Evidencia 12. Registro y protección con BCrypt

Esta captura muestra la creación del usuario, su rol y la protección de la contraseña mediante BCrypt.

![Registro y protección con BCrypt](capturas/investigacion_02/12_registro_bcrypt.png)

### 8.3. Comprobación de las credenciales

Cuando un usuario intenta iniciar sesión, utilizamos el método `comprobarLogin()`.

Primero comprobamos que se hayan recibido el correo y la contraseña.

Después buscamos un usuario con ese correo y utilizamos `passwordEncoder.matches()` para comparar la contraseña introducida con el hash almacenado.

Si ambos datos son correctos, devolvemos el usuario y el proceso de autenticación puede continuar.

### Evidencia 13. Comprobación del inicio de sesión

En esta captura mostramos cómo comprobamos las credenciales utilizando BCrypt.

![Comprobación de credenciales](capturas/investigacion_02/13_login_comprobacion.png)

### 8.4. Control de credenciales incorrectas

Si no recibimos las credenciales necesarias o no encontramos un usuario cuya contraseña coincida, lanzamos una excepción con el código HTTP 401.

De esta forma, impedimos que un usuario acceda con credenciales incorrectas.

### Evidencia 14. Error 401 en el inicio de sesión

Esta captura muestra cómo devolvemos el error `UNAUTHORIZED` cuando falla la autenticación.

![Error 401 por credenciales incorrectas](capturas/investigacion_02/14_login_error_401.png)


## 9. Controlador de autenticación

En SyD Wear utilizamos la clase `AuthController.java` para gestionar el registro y el inicio de sesión de los usuarios.

Este controlador utiliza `UsuarioService` para registrar usuarios y comprobar sus credenciales, y `JwtService` para generar los tokens de autenticación.

### 9.1. Registro de un nuevo cliente

El endpoint `POST /api/auth/registro` recibe los datos del usuario mediante `@RequestBody`.

Primero llamamos a `usuarioService.registrar()` para comprobar los datos y guardar al nuevo cliente.

Después utilizamos sus credenciales para recuperar el usuario registrado.

Finalmente, llamamos a `jwtService.generarToken()` y devolvemos un `TokenDto` que contiene el JWT.

Cuando el registro es correcto, respondemos con el código HTTP 201.

Esto permite que el nuevo cliente obtenga un token al registrarse, sin tener que realizar inmediatamente otra petición de inicio de sesión.

### Evidencia 15. Registro y generación del JWT

En esta captura mostramos cómo registramos un nuevo usuario y generamos su token.

![Registro y generación de JWT](capturas/investigacion_02/15_auth_registro_token.png)

### 9.2. Inicio de sesión

El endpoint `POST /api/auth/login` recibe el correo electrónico y la contraseña mediante un objeto `LoginDto`.

Utilizamos `usuarioService.comprobarLogin()` para verificar las credenciales.

Si son correctas, generamos un nuevo JWT mediante `jwtService.generarToken()`.

El token se devuelve al cliente dentro de un objeto `TokenDto`.

Después, el cliente puede utilizarlo en la cabecera `Authorization` para acceder a las rutas protegidas.

### Evidencia 16. Login y generación del JWT

En esta captura mostramos cómo comprobamos las credenciales y devolvemos el token cuando el inicio de sesión es correcto.

![Login y generación del JWT](capturas/investigacion_02/16_auth_login_token.png)

### 9.3. Resumen del proceso de autenticación

El proceso completo de autenticación de nuestra API funciona así:

1. El usuario se registra o inicia sesión.
2. `UsuarioService` comprueba sus datos y su contraseña mediante BCrypt.
3. `JwtService` genera un token JWT firmado.
4. El cliente recibe el token y lo utiliza en las peticiones protegidas.
5. `JwtFiltro` comprueba el token y busca al usuario.
6. Spring Security verifica sus permisos y permite o rechaza el acceso.

De esta forma separamos la comprobación de las credenciales, la generación de tokens y la autorización de las operaciones.

