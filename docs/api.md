# Contrato API SyD Wear V1

URL base: http://localhost:8080

SyD Wear es una tienda online de ropa casual desarrollada
con Java 21, Spring Boot y Spring Security.

La API utiliza JSON para enviar y recibir datos.

En esta primera versión almacenamos los datos en memoria.
Al reiniciar el servidor se pierden los cambios realizados.

## Autenticación y permisos

Tenemos dos roles:

- CLIENTE: puede consultar productos, gestionar su perfil,
  utilizar el carrito y realizar pedidos.
- ADMIN: puede gestionar productos, categorías, usuarios
  y pedidos de toda la tienda.


Las rutas públicas son:

- POST /api/auth/registro
- POST /api/auth/login

También se permite el acceso a /error para gestionar las respuestas de error.

El resto de peticiones necesitan un token JWT, incluidas las consultas de categorías y productos.

Para acceder a una ruta protegida utilizamos:

Authorization: Bearer TOKEN

Las rutas /api/admin solo permiten el acceso a usuarios con rol ADMIN.


Para acceder a una ruta protegida utilizamos:

Authorization: Bearer TOKEN

Las rutas /api/admin solo permiten el acceso
a usuarios con rol ADMIN.

## Endpoints

### Categorías

| Método | Ruta | Acceso | Entrada | Salida | HTTP |
|---|---|---|---|---|---|
| GET | /api/categorias | Autenticado | - | Lista de CategoriaDto | 200 |
| GET | /api/categorias/{id} | Autenticado | - | CategoriaDto | 200, 404 |
| GET | /api/admin/categorias | ADMIN | - | Lista de CategoriaDto | 200 |
| POST | /api/admin/categorias | ADMIN | CategoriaCrearDto | CategoriaDto | 201, 400, 409 |
| PUT | /api/admin/categorias/{id} | ADMIN | CategoriaCrearDto | CategoriaDto | 200, 400, 404, 409 |
| DELETE | /api/admin/categorias/{id} | ADMIN | - | Sin contenido | 204, 404, 409 |

### Productos

| Método | Ruta | Acceso | Entrada | Salida | HTTP |
|---|---|---|---|---|---|
| GET | /api/productos | Autenticado | Filtros por URL | Lista de ProductoResumenDto | 200, 400 |
| GET | /api/productos/{id} | Autenticado | - | ProductoDetalleDto | 200, 404 |
| GET | /api/productos/destacados | Autenticado | - | Lista de ProductoResumenDto | 200 |
| GET | /api/productos/sku/{sku} | Autenticado | - | ProductoDetalleDto | 200, 404 |
| GET | /api/categorias/{id}/productos | Autenticado | - | Lista de ProductoResumenDto | 200, 404 |
| GET | /api/admin/productos | ADMIN | - | Lista de ProductoDetalleDto | 200 |
| POST | /api/admin/productos | ADMIN | ProductoCrearDto | ProductoDetalleDto | 201, 400, 409 |
| PUT | /api/admin/productos/{id} | ADMIN | ProductoCrearDto | ProductoDetalleDto | 200, 400, 404, 409 |
| DELETE | /api/admin/productos/{id} | ADMIN | - | Sin contenido | 204, 404 |
| PUT | /api/admin/productos/{id}/stock | ADMIN | StockDto | ProductoDetalleDto | 200, 400, 404, 409 |
| PUT | /api/admin/productos/{id}/reactivar | ADMIN | - | ProductoDetalleDto | 200, 404 |
| GET | /api/admin/productos/stock-bajo | ADMIN | umbral (query) | Lista de ProductoResumenDto | 200, 400 |

### Usuarios y autenticación

| Método | Ruta | Acceso | Entrada  | Salida | HTTP |
|---|---|---|----------|---|---|
| POST | /api/auth/registro | Público | RegistroDto | TokenDto | 201, 400, 409 |
| POST | /api/auth/login | Público | LoginDto | TokenDto | 200, 401 |
| GET | /api/usuarios/me | Autenticado | -        | UsuarioDto | 200 |
| PUT | /api/usuarios/me | Autenticado | PerfilDto | UsuarioDto | 200, 400 |
| GET | /api/admin/usuarios | ADMIN | -        | Lista de UsuarioDto | 200 |
| PUT | /api/admin/usuarios/{id}/rol | ADMIN | RolDto   | UsuarioDto | 200, 400, 404, 409 |

### Carrito

| Método | Ruta | Acceso | Entrada | Salida | HTTP |
|---|---|---|---|---|---|
| GET | /api/carrito | Autenticado | - | CarritoDto | 200 |
| POST | /api/carrito/lineas | Autenticado | CarritoAgregarDto | CarritoDto | 201, 400, 404, 409 |
| PUT | /api/carrito/lineas/{productoId} | Autenticado | CarritoCantidadDto | CarritoDto | 200, 400, 404, 409 |
| DELETE | /api/carrito/lineas/{productoId} | Autenticado | - | CarritoDto | 200, 404 |
| DELETE | /api/carrito | Autenticado | - | CarritoDto | 200 |

### Pedidos

| Método | Ruta | Acceso | Entrada | Salida | HTTP |
|---|---|---|---|---|---|
| POST | /api/pedidos | Autenticado | Sin cuerpo | PedidoDto | 201, 400, 409 |
| GET | /api/pedidos | Autenticado | estado (query) | Lista de PedidoDto | 200, 400 |
| GET | /api/pedidos/{id} | Autenticado | - | PedidoDto | 200, 404 |
| PUT | /api/pedidos/{id}/cancelar | Autenticado | - | PedidoDto | 200, 404, 409 |
| GET | /api/admin/pedidos | ADMIN | Filtros por URL | Lista de PedidoDto | 200, 400 |
| GET | /api/admin/pedidos/{id} | ADMIN | - | PedidoDto | 200, 404 |
| PUT | /api/admin/pedidos/{id}/estado | ADMIN | EstadoPedidoDto | PedidoDto | 200, 400, 404, 409 |

Los códigos de estas tablas representan las respuestas
previstas. Los errores de autenticación y permisos
también pueden producir HTTP 401 y 403.

## Filtros de productos

GET /api/productos permite combinar varios filtros.

Los parámetros disponibles son:

- categoriaId: identificador de la categoría.
- q: texto para buscar productos.
- precioMin: precio mínimo.
- precioMax: precio máximo.
- soloDisponibles: true o false.
- orden: NOMBRE, PRECIO o NOVEDAD.
- direccion: ASC o DESC.
- talla: talla del producto.
- color: color del producto.

La búsqueda de texto no distingue entre mayúsculas
y minúsculas ni entre letras con o sin tilde.

Por defecto, los productos se ordenan
por NOMBRE en dirección ASC.

Ejemplos:

GET /api/productos?q=camiseta

GET /api/productos?categoriaId=1

GET /api/productos?precioMin=20&precioMax=50

GET /api/productos?soloDisponibles=true

GET /api/productos?orden=PRECIO&direccion=DESC

GET /api/productos?talla=M&color=Negro

GET /api/productos?categoriaId=1&precioMax=30&talla=M

## Administración de productos

Los administradores pueden crear, modificar,
retirar y reactivar productos.

Cada producto tiene:

- Identificador.
- SKU único.
- Nombre.
- Descripción.
- Precio.
- Stock.
- Imagen.
- Categoría.
- Talla.
- Color.
- Estado activo o retirado.
- Indicador de producto destacado.

El SKU se normaliza a mayúsculas
y no puede repetirse en otro producto.

Al retirar un producto no se elimina
su información del sistema.

Un producto retirado puede reactivarse.

### Modificación del stock

Utilizamos StockDto para indicar la cantidad
que queremos sumar o restar al stock actual.

El stock no puede quedar por debajo de cero.

Para consultar productos con pocas unidades usamos:

GET /api/admin/productos/stock-bajo

Por defecto, el umbral es de 5 unidades.

También podemos cambiarlo:

GET /api/admin/productos/stock-bajo?umbral=3

## Usuarios

Los usuarios pueden registrarse e iniciar sesión.

### Registro

POST /api/auth/registro

Ejemplo de cuerpo JSON:

```json
{
  "email": "cliente@correo.com",
  "nombre": "Cliente Prueba",
  "direccionEnvio": "Jaén",
  "password": "ContrasenaDePrueba123!"
}
```

Si los datos son válidos, el usuario se crea
con el rol CLIENTE.

Las contraseñas se almacenan utilizando BCrypt.

### Inicio de sesión

POST /api/auth/login

Ejemplo de cuerpo JSON:

```json
{
  "email": "cliente@correo.com",
  "password": "ContrasenaDePrueba123!"
}
```

Cuando los datos son correctos,
la API devuelve un token JWT.

Los tokens tienen una duración de una hora.

### Perfil

GET /api/usuarios/me permite consultar
los datos del usuario autenticado.

PUT /api/usuarios/me permite modificar
el nombre y la dirección de envío.

Ejemplo:

```json
{
  "nombre": "Cliente Prueba",
  "direccionEnvio": "Calle Mayor 10, Jaén"
}
```

### Administrador

El administrador inicial se crea al arrancar
la aplicación cuando está configurada
la variable de entorno SYD_ADMIN_PASSWORD.

Su correo de pruebas es:

admin@sydwear.local

La clave para firmar los JWT se obtiene de
la variable de entorno SYD_JWT_SECRET.

Esta clave debe estar codificada en Base64
y contener al menos 256 bits.

No incluimos contraseñas ni claves privadas
en el repositorio.

## Carrito de compra

Cada usuario autenticado tiene su propio carrito.

Puede consultar el carrito, añadir productos,
modificar cantidades, eliminar líneas y vaciarlo.

### Añadir un producto

POST /api/carrito/lineas

Ejemplo de cuerpo JSON:

```json
{
  "productoId": 1,
  "cantidad": 2
}
```

### Modificar la cantidad

PUT /api/carrito/lineas/1

Ejemplo de cuerpo JSON:

```json
{
  "cantidad": 3
}
```

### Eliminar un producto

DELETE /api/carrito/lineas/1

### Vaciar el carrito

DELETE /api/carrito

El servidor devuelve el carrito actualizado.

### Cálculo del carrito

El máximo configurado es de 10 unidades por producto.

El subtotal se calcula usando
el precio actual de los productos.

Los gastos de envío son de 4,99 euros.

Si el subtotal es igual o superior a 60 euros,
el envío es gratuito.

Si el carrito está vacío,
los gastos de envío son de 0 euros.

El carrito devuelve los siguientes datos:

- lineas
- numeroArticulos
- subtotal
- gastosEnvio
- total
- faltanEnvioGratis
- avisos

Los avisos permiten informar de posibles problemas
con los productos del carrito.

## Pedidos

Los pedidos se crean a partir del carrito del usuario.

### Crear un pedido

POST /api/pedidos

Esta petición no necesita un cuerpo JSON.

Para crear el pedido comprobamos:

- Que el carrito no esté vacío.
- Que el usuario tenga una dirección de envío.
- Que los productos estén activos.
- Que las cantidades sean correctas.
- Que exista stock suficiente.

Cuando se crea correctamente:

1. Guardamos los productos comprados.
2. Guardamos el precio de cada producto.
3. Calculamos subtotal, gastos de envío y total.
4. Creamos el pedido con estado PENDIENTE.
5. Descontamos las unidades del stock.
6. Vaciamos el carrito.

El servidor devuelve HTTP 201.

### Consultar pedidos

GET /api/pedidos

Podemos filtrar por estado:

GET /api/pedidos?estado=PENDIENTE

GET /api/pedidos?estado=CANCELADO

Para consultar un pedido concreto:

GET /api/pedidos/1

Un cliente solo puede consultar sus propios pedidos.

### Cancelar un pedido

PUT /api/pedidos/1/cancelar

La cancelación solo se permite cuando
el estado actual admite ese cambio.

Al cancelar un pedido se devuelve
el stock de los productos al catálogo.

### Administración de pedidos

El administrador puede consultar
los pedidos de todos los usuarios.

GET /api/admin/pedidos

Los filtros disponibles son:

- estado
- desde
- hasta
- email

Ejemplo:

GET /api/admin/pedidos?estado=PENDIENTE

GET /api/admin/pedidos?email=cliente@correo.com

Las fechas utilizan el formato yyyy-MM-dd.

Los filtros de fechas incluyen
los días inicial y final.

Para consultar un pedido concreto:

GET /api/admin/pedidos/1

Para modificar su estado:

PUT /api/admin/pedidos/1/estado

Ejemplo de cuerpo JSON:

```json
{
  "estado": "CANCELADO"
}
```

Los cambios de estado se comprueban
con las reglas definidas en EstadoPedido.

Si el cambio no está permitido,
la API devuelve un error de conflicto.

## Códigos HTTP

Los principales códigos utilizados son:

| Código | Significado |
|---|---|
| 200 | Petición realizada correctamente |
| 201 | Recurso creado correctamente |
| 204 | Operación correcta sin contenido |
| 400 | Datos incorrectos o petición no válida |
| 401 | Usuario no autenticado o token inválido |
| 403 | Usuario sin permisos suficientes |
| 404 | Recurso no encontrado |
| 409 | Conflicto con los datos actuales |

La aplicación no muestra trazas internas
de las excepciones en sus respuestas.

## Pruebas con Postman

Utilizamos Postman para comprobar
el funcionamiento de nuestra API.

Hemos realizado peticiones GET, POST,
PUT y DELETE.

Las pruebas incluyen:

- Consultar categorías y productos.
- Aplicar filtros al catálogo.
- Registrar usuarios e iniciar sesión.
- Comprobar la autenticación JWT.
- Comprobar los permisos de CLIENTE y ADMIN.
- Añadir y eliminar productos del carrito.
- Modificar cantidades.
- Crear y consultar pedidos.
- Cancelar pedidos y recuperar stock.
- Comprobar respuestas de error.

La colección de Postman se guardará
en la carpeta postman del repositorio.

## Documentación

En esta versión utilizamos archivos Markdown
para documentar el funcionamiento de la API.

La documentación está distribuida en:

- README.md: presentación y ejecución.
- docs/api.md: contrato de la API.
- docs/modelo.md: entidades y relaciones.
- docs/acuerdos.md: decisiones del equipo.

Swagger se incorporará en una versión posterior.
