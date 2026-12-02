# SyD Wear

Tienda online de ropa casual desarrollada para el modulo
de Programacion Web Avanzada de 2º DAW.

## Integrantes - Pareja 8

- Samuel Chillon Martinez - Rama samuel.
- Diego García Escobedo- Rama diego.

## Tematica

Nuestra tienda estara dedicada a la venta de ropa casual.

Las categorias iniciales seran:

- Camisetas.
- Sudaderas.
- Pantalones.

Cada producto tendra su propia talla, color y stock.

## Tecnologias

- Java 21.
- Spring Boot 3.5.6.
- Maven.
- Spring Web.
- Git y GitHub.
- Postman.

## Modelo

Categoria, Producto, Usuario, Carrito, LineaCarrito,
Pedido y LineaPedido.

Enumerados: Rol y EstadoPedido.

## Documentacion

- [Modelo del proyecto](docs/modelo.md)
- [Contrato de la API](docs/api.md)

## Estado del proyecto

Versión 1 con las funcionalidades principales implementadas.

Los datos se almacenan en memoria, por lo que se reinician
cada vez que se vuelve a ejecutar la aplicación.

Las funcionalidades principales están implementadas y se han
realizado pruebas de los endpoints con Postman.

La colección de pruebas y sus evidencias se incluyen
en la documentación del proyecto.

## Documentación técnica

### Tecnologías utilizadas

SyD Wear es una tienda de ropa desarrollada con:

- Java 21
- Spring Boot
- Spring Security
- JWT para la autenticación
- BCrypt para proteger las contraseñas
- Maven para gestionar las dependencias
- Postman para realizar las pruebas de la API
- Git y GitHub para el trabajo en equipos

### Estructura del proyecto

El backend está organizado en diferentes paquetes:

- controller: recibe las peticiones HTTP y devuelve las respuestas.
- service: contiene la lógica de negocio de nuestra tienda.
- model: define las entidades del proyecto.
- dto: contiene los objetos utilizados para intercambiar datos.
- security: configura la autenticación y los permisos.
- exception: contiene las excepciones utilizadas para controlar errores.

### Datos de la aplicación

En esta primera versión utilizamos datos almacenados en memoria.

Al iniciar la aplicación se cargan tres categorías y doce productos de ropa.

Los usuarios, carritos y pedidos se gestionan durante la ejecución del servidor.

Al reiniciar la aplicación, los cambios realizados en memoria se pierden.

### Configuración y ejecución

1. Tener instalado Java 21.
2. Abrir el proyecto con IntelliJ IDEA.
3. Cargar las dependencias Maven.
4. Configurar las variables de entorno necesarias.
5. Ejecutar la clase TiendaApplication.
6. El servidor se inicia en http://localhost:8080.

Variables de entorno necesarias:

- SYD_ADMIN_PASSWORD: contraseña del administrador de pruebas.
- SYD_JWT_SECRET: clave secreta en Base64 para firmar los tokens JWT.

La clave JWT debe tener al menos 256 bits.


Para configurar las variables en IntelliJ IDEA:

1. Abrir Run > Edit Configurations.
2. Seleccionar TiendaApplication.
3. Buscar Environment variables.
4. Añadir SYD_ADMIN_PASSWORD con una contraseña de administrador.
5. Añadir SYD_JWT_SECRET con una clave aleatoria en Base64.
6. Guardar la configuración y ejecutar la aplicación.

Para generar una clave JWT desde Windows PowerShell:

```powershell
$bytes = New-Object byte[] 32
$generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generador.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Cada persona puede generar su propia clave para ejecutar el proyecto.

También se incluye el archivo
`backend/src/main/resources/application-example.properties`
como referencia de configuración.


No guardamos estas contraseñas ni claves en el repositorio.

### Autenticación y permisos

Los usuarios pueden registrarse e iniciar sesión.

Cuando un usuario inicia sesión correctamente, recibe un token JWT.

Este token se envía en las peticiones protegidas utilizando:

Authorization: Bearer TOKEN

Existen dos roles:

- CLIENTE: puede consultar su perfil, gestionar su carrito y realizar pedidos.
- ADMIN: puede administrar categorías, productos, usuarios y pedidos.

En esta primera versión, las únicas rutas públicas de la API son las utilizadas para registrarse e iniciar sesión:

- `POST /api/auth/registro`
- `POST /api/auth/login`

La configuración también permite el acceso a `/error` para gestionar las respuestas de error.

El resto de las rutas requieren autenticación mediante un token JWT válido, incluyendo las consultas del catálogo de productos y categorías.

Las rutas administrativas que comienzan por `/api/admin/` requieren, además, el rol `ADMIN`.

Por tanto, los usuarios con rol `CLIENTE` pueden consultar el catálogo, gestionar su perfil, utilizar el carrito y realizar pedidos, mientras que los administradores disponen de permisos adicionales para gestionar los recursos de la tienda.

### Funcionamiento de la tienda

La API permite:

- Consultar, buscar, filtrar y ordenar productos.
- Gestionar las categorías.
- Registrar usuarios e iniciar sesión.
- Consultar y modificar el perfil.
- Añadir, modificar y eliminar productos del carrito.
- Crear pedidos con los productos del carrito.
- Consultar y cancelar pedidos.
- Gestionar productos, usuarios y pedidos como administrador.

Los gastos de envío son de 4,99 euros.

Los pedidos con un subtotal igual o superior a 60 euros
tienen envío gratuito.

### Pruebas realizadas

Utilizamos Postman para comprobar los endpoints.

Hemos probado operaciones GET, POST, PUT y DELETE.

También comprobamos diferentes códigos HTTP:

- 200: operación realizada correctamente.
- 201: recurso creado.
- 204: operación correcta sin contenido.
- 400: petición incorrecta.
- 401: usuario no autenticado.
- 403: acceso prohibido.
- 404: recurso no encontrado.
- 409: conflicto con los datos.

La colección de Postman se incluye en el proyecto
como parte de las evidencias de la versión 1.

## Pruebas de la API con Postman

Para comprobar el funcionamiento de la API hemos preparado una colección de Postman con 47 peticiones, organizadas en seis carpetas: autenticación, categorías, productos, usuarios, carrito y pedidos.

La colección se encuentra en:

`postman/SyD_Wear_Version_1.postman_collection.json`

### 1. Preparar el proyecto

Antes de realizar las pruebas, hay que arrancar el backend de Spring Boot desde IntelliJ IDEA.

Es necesario tener configuradas las variables de entorno `SYD_ADMIN_PASSWORD` y `SYD_JWT_SECRET`, siguiendo las instrucciones de configuración del proyecto.

La API se ejecuta en `http://localhost:8080`.

### 2. Importar la colección

1. Abrir Postman.
2. Pulsar **Import**.
3. Seleccionar el archivo JSON de la carpeta `postman`.
4. Comprobar que aparece la colección **SyD Wear - Version 1**.

### 3. Configurar las variables

Dentro de la colección, abrir la pestaña **Variables**.

- `baseUrl`: `http://localhost:8080`
- `passwordPrueba`: contraseña elegida para registrar y utilizar un cliente de pruebas.
- `tokenCliente`: se genera automáticamente al iniciar sesión como cliente.
- `tokenAdmin`: se genera automáticamente al iniciar sesión como administrador.

No se incluyen contraseñas ni tokens reales en el archivo exportado.

### 4. Iniciar sesión

**Cliente:**

1. Ejecutar la petición **Registrar Usuario** con el correo `samu@correo.com` y la contraseña definida en `passwordPrueba`.
2. Ejecutar **Iniciar sesión** con ese mismo correo y contraseña.
3. Si la respuesta es `200 OK`, el script de Postman guarda automáticamente el JWT en `tokenCliente`.

**Administrador:**

1. Abrir la petición **Iniciar sesión**.
2. Cambiar el correo por `admin@sydwear.local`.
3. En el Body de la petición, introducir la contraseña configurada en SYD_ADMIN_PASSWORD. No guardar esa contraseña en el repositorio ni sustituir permanentemente passwordPrueba por ella.
4. Ejecutar la petición. El script guarda automáticamente el JWT en `tokenAdmin`.

Para las pruebas posteriores, las peticiones utilizan el token correspondiente al cliente o al administrador.

### 5. Realizar las pruebas

Las peticiones permiten comprobar las principales funcionalidades de la API, así como las validaciones y los errores HTTP.

Algunos ejemplos necesitan que previamente se hayan creado productos, usuarios o pedidos. Los identificadores utilizados en las URL son ejemplos de las pruebas realizadas y pueden variar.

Los datos se almacenan en memoria, por lo que se reinician al volver a arrancar el backend.

Las capturas de las pruebas realizadas están disponibles en `docs/capturas/postman/`.

### Documentación adicional

Los archivos de la carpeta docs contienen información
más detallada sobre la API, los modelos y las
decisiones tomadas durante el desarrollo.
