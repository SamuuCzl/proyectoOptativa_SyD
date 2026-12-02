
# Acuerdos del equipo - SyD Wear

## Integrantes

Somos la pareja 8 del módulo de Programación Web Avanzada
de 2º DAW.

Los integrantes del proyecto somos:

- Samuel Chillón Martínez.
- Diego García Escobedo.

Nuestra tienda se llama SyD Wear y está dedicada
a la venta de ropa casual.

## Organización del trabajo

Hemos repartido las tareas para poder avanzar
en diferentes partes del proyecto.

### Samuel

Se ha encargado principalmente de:

- Gestión de categorías.
- Desarrollo del carrito de compra.
- Desarrollo de pedidos.
- Investigación 01 sobre Git y GitHub.
- Preparación de la colección de Postman.
- Pruebas y capturas de funcionamiento.

### Diego

Se ha encargado principalmente de:

- Gestión de productos.
- Filtros y búsquedas del catálogo.
- Validaciones y normalización de SKU.
- Mejoras de autenticación y seguridad JWT.
- Revisión de controladores y servicios.
- Configuración del administrador de pruebas.
- Documentación técnica del proyecto.
- Investigación 02 sobre autenticación JWT.

Estas responsabilidades no impiden que ambos
revisemos y mejoremos otras partes del código.

## Organización del repositorio

Utilizamos Git y GitHub para compartir
el código y controlar los cambios.

El repositorio contiene las siguientes ramas:

- main: versión preparada para la entrega.
- develop: integración del trabajo de ambos.
- samuel: desarrollo de las tareas de Samuel.
- diego: desarrollo de las tareas de Diego.

Cada integrante trabaja principalmente
en su propia rama.

## Commits y Pull Requests

Realizamos commits para guardar los cambios
que vamos introduciendo.

Intentamos que los commits tengan mensajes claros
que expliquen el trabajo realizado.

Cuando terminamos una funcionalidad:

1. Guardamos los cambios.
2. Realizamos un commit.
3. Subimos los cambios a GitHub.
4. Creamos una Pull Request hacia develop.
5. El otro compañero revisa los cambios.
6. Integramos el trabajo cuando está aprobado.

De esta manera evitamos trabajar directamente
sobre la rama main.

## Decisiones técnicas

### Tecnologías

Hemos decidido utilizar:

- Java 21.
- Spring Boot 3.5.6.
- Maven.
- Spring Web.
- Spring Security.
- JWT.
- BCrypt.
- Postman.
- Git y GitHub.

### Datos en memoria

En la versión 1 no utilizamos una base de datos.

Guardamos los datos en memoria porque
es lo establecido para esta primera versión.

Al reiniciar el servidor, los cambios se pierden.

### Organización del código

Separamos el proyecto en paquetes:

- controller.
- service.
- model.
- dto.
- security.
- exception.

Los controladores reciben las peticiones HTTP.

Los servicios contienen la lógica de negocio.

Los DTO permiten controlar los datos
que enviamos y recibimos mediante la API.

### Seguridad

Utilizamos JWT para identificar
a los usuarios que han iniciado sesión.

Las contraseñas se protegen con BCrypt.

Tenemos dos roles:

- CLIENTE.
- ADMIN.

Las rutas administrativas necesitan
un usuario con rol ADMIN.

Las claves y contraseñas de configuración
se guardan en variables de entorno,
sin incluirlas en el repositorio.

### Catálogo

Nuestra tienda tiene tres categorías iniciales:

- Camisetas.
- Sudaderas.
- Pantalones.

Cada producto tiene un SKU único,
además de talla, color, precio y stock.

Los administradores pueden gestionar
los productos y las categorías.

### Carrito y pedidos

Cada usuario utiliza su propio carrito.

Los gastos de envío son de 4,99 euros.

El envío es gratuito cuando el subtotal
alcanza los 60 euros.

Los pedidos guardan el precio y el nombre
de los productos en el momento de la compra.

Al crear un pedido se descuenta el stock.

Cuando se cancela un pedido válido,
se devuelve el stock correspondiente.

## Pruebas

Utilizamos Postman para comprobar
el funcionamiento de los endpoints.

Probamos operaciones GET, POST, PUT y DELETE.

También revisamos las respuestas de error
y los permisos de los distintos usuarios.

La colección de Postman se incluirá
en el repositorio para documentar las pruebas.

## Documentación

La documentación del proyecto se organiza en:

- README.md: explicación general y ejecución.
- docs/modelo.md: entidades y relaciones.
- docs/api.md: endpoints de la API.
- docs/acuerdos.md: organización y decisiones.
- docs/imagenes.md: recursos gráficos.

También prepararemos la memoria de la versión 1
con las investigaciones y las evidencias del trabajo.

## Entrega

Antes de realizar la entrega revisaremos
el funcionamiento del proyecto completo.

Los cambios de ambos compañeros se integrarán
en develop y posteriormente en main.

La versión final se identificará
mediante la etiqueta v1.

La entrega se realizará siguiendo
las instrucciones del profesor.
