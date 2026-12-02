
# Modelo SyD Wear

SyD Wear es una tienda online de ropa casual.

En esta primera versión utilizamos clases Java
para representar los datos de la aplicación.

Los datos se almacenan en memoria,
sin utilizar una base de datos.

## Entidades principales

### Categoria

Representa una categoría de nuestra tienda.

Tenemos tres categorías iniciales:

- Camisetas.
- Sudaderas.
- Pantalones.

Cada categoría puede tener varios productos.

### Producto

Representa una prenda disponible en nuestra tienda.

Cada producto contiene información como:

- ID.
- SKU.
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
- Fecha de creación.

Cada SKU identifica una variante concreta de una prenda.

Por ejemplo, una camiseta blanca de talla M
y otra de talla L tienen SKU diferentes.

Cada producto pertenece a una categoría.

### Usuario

Representa a una persona registrada.

Contiene información como:

- ID.
- Correo electrónico.
- Nombre.
- Dirección de envío.
- Rol.
- Fecha de alta.
- Contraseña protegida con BCrypt.

Los usuarios pueden tener rol CLIENTE o ADMIN.

Cada usuario puede gestionar su propio carrito
y realizar varios pedidos.

### Carrito

Representa el carrito de compra de un usuario.

Contiene las líneas de los productos
que el usuario quiere comprar.

El carrito permite calcular:

- Número de artículos.
- Subtotal.
- Gastos de envío.
- Total.
- Cantidad pendiente para el envío gratuito.
- Avisos sobre los productos.

### LineaCarrito

Representa un producto añadido al carrito.

Cada línea guarda:

- Producto.
- Cantidad.

Los importes se calculan utilizando
el precio actual del producto.

### Pedido

Representa una compra realizada por un usuario.

Cada pedido contiene:

- ID.
- Código.
- Usuario.
- Fecha.
- Estado.
- Dirección de envío.
- Subtotal.
- Gastos de envío.
- Total.
- Líneas del pedido.

Los pedidos se crean a partir del carrito.

Cuando se realiza una compra,
se descuenta el stock de los productos.

### LineaPedido

Representa uno de los productos comprados.

Cada línea guarda:

- Producto.
- Nombre del producto.
- Precio unitario de la compra.
- Cantidad.
- Subtotal de la línea.

Guardamos el nombre y el precio en el momento
de realizar la compra.

Así podemos consultar los datos originales
aunque posteriormente cambie el producto.

## Enumerados

### Rol

Utilizamos dos roles:

- CLIENTE: usuario normal de nuestra tienda.
- ADMIN: usuario con permisos de administración.

### EstadoPedido

Representa el estado de un pedido.

Incluye el estado PENDIENTE
y el estado CANCELADO.

Los cambios de estado están controlados
por las reglas de EstadoPedido.

No se permite realizar cualquier cambio de estado.

## Relaciones entre entidades

Las relaciones principales son:

- Una categoría puede tener varios productos.
- Cada producto pertenece a una categoría.
- Un usuario puede tener un carrito.
- Un carrito puede tener varias líneas.
- Cada línea del carrito hace referencia a un producto.
- Un usuario puede realizar varios pedidos.
- Cada pedido pertenece a un usuario.
- Un pedido puede tener varias líneas.
- Cada línea del pedido hace referencia a un producto.

## Tipos de datos

Utilizamos los siguientes tipos:

- Long para los identificadores.
- String para textos y códigos.
- int para cantidades y stock.
- BigDecimal para precios e importes.
- LocalDateTime para las fechas.
- boolean para indicar estados.
- List para almacenar colecciones.
- Enum para roles y estados de pedidos.

BigDecimal permite trabajar con importes
sin los problemas habituales de precisión
de los números decimales de tipo double.

## Organización de los datos

### CatalogoDatosService

Esta clase almacena en memoria:

- Categorías.
- Productos.
- Usuarios.

Al iniciar el servidor se cargan
tres categorías y doce productos.

También se puede crear un administrador inicial
mediante la configuración del entorno.

### CarritoService

Se encarga de gestionar los carritos.

Permite:

- Consultar el carrito.
- Añadir productos.
- Modificar cantidades.
- Eliminar productos.
- Vaciar el carrito.
- Calcular los importes.
- Comprobar posibles problemas.

### PedidoService

Se encarga de gestionar los pedidos.

Permite:

- Crear pedidos.
- Consultar pedidos de un usuario.
- Filtrar pedidos por estado.
- Cancelar pedidos.
- Consultar pedidos como administrador.
- Modificar estados.
- Descontar y devolver stock.

CarritoService y PedidoService utilizan
los productos almacenados en CatalogoDatosService.

De esta forma trabajan con los mismos objetos
y las modificaciones del stock se reflejan
en el catálogo mientras el servidor está funcionando.

## Persistencia de datos

En la versión 1 utilizamos listas en memoria.

No utilizamos una base de datos.

Esto significa que:

- Los productos iniciales se cargan al arrancar.
- Los nuevos usuarios se guardan temporalmente.
- Los carritos se mantienen durante la ejecución.
- Los pedidos se almacenan durante la ejecución.
- Los cambios se pierden al reiniciar el servidor.

La persistencia en una base de datos
se podrá incorporar en versiones posteriores.
