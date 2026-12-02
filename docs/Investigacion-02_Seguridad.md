
# Investigación 02 — Autenticación y seguridad

**Proyecto:** SyD Wear — Versión 1

**Módulo:** Programación Web Avanzada — 2º DAW

**Integrantes:** Samuel Chillón Martínez y Diego García Escobedo

## 1. Introducción

En SyD Wear hemos utilizado Spring Security para controlar el acceso a nuestra API REST.

En SyD Wear hemos configurado la autenticación para que los usuarios puedan registrarse e iniciar sesión sin disponer previamente de un token JWT.

El resto de las operaciones requieren autenticación, incluyendo las consultas de productos y categorías, la gestión del carrito, los pedidos y el perfil de usuario.

Además, hemos diferenciado los roles CLIENTE y ADMIN para impedir que los clientes realicen operaciones administrativas.

## 2. Configuración de seguridad y permisos

La clase `SeguridadConfig.java` establece qué rutas son públicas y cuáles están protegidas.

Hemos configurado las siguientes reglas:

- `POST /api/auth/registro`: permite registrar nuevos usuarios sin estar autenticado.
- `POST /api/auth/login`: permite iniciar sesión sin disponer de un token JWT.
- `/error`: permite gestionar las respuestas de error.
- `/api/admin/**`: requiere autenticación y el rol ADMIN.
- El resto de las rutas, incluyendo las consultas del catálogo, requieren autenticación mediante JWT.

Estas reglas se han implementado mediante `authorizeHttpRequests()`, utilizando `permitAll()`, `hasRole("ADMIN")` y `authenticated()`.

De esta manera, los usuarios autenticados pueden consultar los productos y categorías, mientras que las operaciones administrativas quedan reservadas a los usuarios con el rol ADMIN.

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


## 10. Pruebas de seguridad con Postman

Para comprobar que la autenticación y la autorización funcionan correctamente en SyD Wear, hemos realizado diferentes peticiones utilizando Postman.

Hemos utilizado la colección de peticiones de la versión 1 de nuestro proyecto.

### 10.1. Inicio de sesión correcto

Primero hemos registrado un usuario de prueba mediante el endpoint `POST /api/auth/registro`, obteniendo una respuesta HTTP 201.

Después hemos realizado una petición POST a `/api/auth/login`, utilizando el correo electrónico y la contraseña del usuario registrado.

Al introducir las credenciales correctas, la API devuelve un código HTTP 200 y genera un token JWT.

Este token permite al cliente identificarse cuando realiza peticiones a las rutas protegidas.

### Evidencia 17. Inicio de sesión correcto

En esta captura mostramos cómo la API permite iniciar sesión correctamente utilizando las credenciales del usuario registrado.

![Inicio de sesión correcto](capturas/investigacion_02/17_login_correcto_200.png)


### 10.2. Acceso sin token de autenticación

Para comprobar que las rutas protegidas requieren autenticación, hemos realizado una petición GET al endpoint `/api/usuarios/me` sin enviar ningún token JWT.

En Postman hemos seleccionado la opción `No Auth` para realizar la petición sin autenticación.

La API devuelve un código HTTP 401 Unauthorized, impidiendo que un usuario sin autenticar pueda acceder a los datos del perfil.

De esta forma comprobamos que Spring Security protege correctamente esta ruta.

### Evidencia 18. Acceso sin autenticación

En esta captura mostramos cómo la API rechaza una petición a una ruta protegida cuando no se proporciona un token JWT.

![Acceso sin autenticación](capturas/investigacion_02/18_sin_token_401.png)


### 10.3. Acceso sin permisos de administrador

Para comprobar que los permisos de los usuarios funcionan correctamente, hemos realizado una petición GET al endpoint `/api/admin/productos` utilizando el token JWT de un usuario con el rol CLIENTE.

En Postman hemos seleccionado la opción `Bearer Token` y utilizado la variable `tokenCliente`.

Aunque el usuario está autenticado correctamente, no dispone del rol ADMIN necesario para acceder a esta ruta.

La API devuelve un código HTTP 403 Forbidden junto al mensaje "Acceso prohibido".

De esta forma comprobamos que un cliente no puede acceder a las operaciones reservadas para los administradores.

### Evidencia 19. Acceso denegado por falta de permisos

En esta captura mostramos cómo la API rechaza una petición realizada por un cliente a una ruta reservada para administradores.

![Acceso denegado por falta de permisos](capturas/investigacion_02/19_cliente_sin_permisos_403.png)

### 10.4. Resumen de los resultados

| Prueba realizada | Resultado esperado | Resultado obtenido |
| --- | --- | --- |
| Registro de usuario | 201 Created | 201 Created |
| Inicio de sesión correcto | 200 OK | 200 OK |
| Acceso sin token | 401 Unauthorized | 401 Unauthorized |
| Acceso de cliente a una ruta de administrador | 403 Forbidden | 403 Forbidden |

Todas las pruebas realizadas han devuelto los códigos HTTP esperados.

Con estas comprobaciones hemos demostrado que el registro, el inicio de sesión y las restricciones de acceso de las rutas probadas funcionan correctamente.


## 11. Comparación de alternativas de autenticación

Antes de elegir el sistema de autenticación para SyD Wear, hemos considerado las tres alternativas propuestas para el proyecto: Spring Security, Firebase Authentication y Supabase Auth.

### 11.1. Spring Security

Spring Security es un framework de seguridad que se integra con Spring Boot y permite controlar la autenticación y los permisos de los usuarios.

En nuestro proyecto lo hemos utilizado junto con la biblioteca JJWT para generar y validar tokens JWT, y BCrypt para proteger las contraseñas.

Ventajas:

- Integración directa con Spring Boot.
- Control de los permisos y las rutas protegidas.
- Posibilidad de gestionar nuestros propios usuarios y roles.
- No necesitamos contratar ni configurar un servicio externo de autenticación.

Desventajas:

- Requiere una mayor cantidad de código y configuración.
- Debemos encargarnos de generar y validar los tokens.
- Somos responsables de mantener correctamente la seguridad.

### 11.2. Firebase Authentication

Firebase Authentication es un servicio de Google que facilita el registro y el inicio de sesión de los usuarios.

Permite utilizar diferentes métodos de autenticación, como correo electrónico y contraseña o cuentas de Google.

Ventajas:

- Facilita la implementación del registro y el inicio de sesión.
- Permite utilizar diferentes proveedores de identidad.
- El servicio gestiona gran parte del proceso de autenticación.

Desventajas:

- Requiere configurar un proyecto en Firebase.
- En su modalidad habitual dependemos de un servicio externo.
- Debemos integrar la comprobación de sus tokens y los permisos con nuestro backend.

### 11.3. Supabase Auth

Supabase Auth es un sistema de autenticación que permite gestionar usuarios y sesiones utilizando tokens JWT.

Forma parte de la plataforma Supabase y permite utilizar diferentes métodos de inicio de sesión.

Ventajas:

- Facilita la gestión de usuarios y sesiones.
- Utiliza tokens JWT.
- Ofrece diferentes métodos de autenticación.
- Puede integrarse con PostgreSQL.

Desventajas:

- Requiere configurar e integrar Supabase.
- Añade una tecnología adicional a nuestro proyecto.
- Debemos adaptar nuestro backend para comprobar la autenticación y los permisos.

### 11.4. Tabla comparativa

| Característica | Spring Security | Firebase Authentication | Supabase Auth |
| --- | --- | --- | --- |
| Integración directa con Spring Boot | Sí | Requiere integración | Requiere integración |
| Autenticación mediante tokens | Sí, con nuestra implementación | Sí | Sí |
| Gestión de usuarios | Propia | Gestionada por Firebase | Gestionada por Supabase Auth |
| Control de roles | Configurado en nuestra API | Requiere configuración | Requiere configuración |
| Servicio externo obligatorio | No | Habitualmente sí | No, admite alojamiento propio |
| Configuración inicial | Mayor | Menor | Menor |
| Control sobre la implementación | Alto | Parcial | Depende de la configuración |

## 12. Justificación de nuestra elección

Hemos elegido Spring Security junto con JWT porque nuestro backend está desarrollado con Spring Boot.

Esta alternativa nos permite integrar la seguridad directamente en nuestra aplicación y mantener el control sobre los usuarios, las contraseñas y los permisos.

También nos permite trabajar con los datos almacenados en memoria durante la versión 1, sin necesidad de configurar un servicio externo.

Para nuestro proyecto consideramos importante comprender cómo funciona el proceso completo de autenticación, desde que un usuario introduce sus credenciales hasta que accede a una ruta protegida.

Aunque Spring Security requiere más configuración, nos permite aprender cómo funcionan los filtros, los roles, los tokens JWT y la protección de contraseñas.

Además, podremos conservar y adaptar esta implementación cuando incorporemos la base de datos en la versión 2.

### 12.1. Dificultades y aspectos importantes de la implementación

Durante la implementación hemos tenido que prestar especial atención a los siguientes aspectos:

- Diferenciar las rutas públicas de las protegidas.
- Configurar los permisos correspondientes a los roles CLIENTE y ADMIN.
- Generar y validar correctamente los tokens JWT.
- Proteger las contraseñas mediante BCrypt.
- Mantener la clave secreta fuera del repositorio de GitHub.
- Diferenciar los errores HTTP 401 y 403.

Para comprobar el funcionamiento de la autenticación y los permisos hemos utilizado Postman.

Las pruebas realizadas nos han permitido verificar que las rutas probadas responden correctamente dependiendo de la autenticación y los permisos del usuario.

## 13. Conclusiones

Con esta investigación hemos aprendido a incorporar un sistema de autenticación y autorización en una API REST desarrollada con Spring Boot.

Hemos implementado Spring Security para controlar el acceso a las rutas de SyD Wear, JWT para identificar a los usuarios y BCrypt para proteger sus contraseñas.

También hemos aprendido la diferencia entre autenticación y autorización.

La autenticación permite comprobar quién es el usuario, mientras que la autorización permite determinar qué operaciones puede realizar.

Mediante las pruebas realizadas en Postman hemos comprobado que un usuario puede registrarse e iniciar sesión correctamente, que las rutas protegidas rechazan las peticiones sin autenticación y que un cliente no puede acceder a la ruta de administrador que hemos probado.

Consideramos que Spring Security es una alternativa adecuada para nuestro proyecto porque se integra directamente con Spring Boot y nos permite comprender y controlar el funcionamiento de la seguridad de nuestra API.

## 14. Fuentes consultadas

- [Documentación oficial de Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Security - Protección de contraseñas](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)
- [Repositorio oficial de JJWT](https://github.com/jwtk/jjwt)
- [Documentación oficial de Firebase Authentication](https://firebase.google.com/docs/auth)
- [Documentación oficial de Supabase Auth](https://supabase.com/docs/guides/auth)
- [Supabase - JSON Web Tokens](https://supabase.com/docs/guides/auth/jwts)
- [Enunciado general del proyecto](https://matmonsan.github.io/opt-daw/proyecto/enunciado_proyecto.html)
- [Versión 1](https://matmonsan.github.io/opt-daw/proyecto/versiones/version_1.html)
