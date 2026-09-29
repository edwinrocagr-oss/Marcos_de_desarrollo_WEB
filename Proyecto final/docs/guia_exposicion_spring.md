# Guía sencilla para exponer el proyecto Spring

Esta guía es para explicar qué hace el proyecto y cómo se relaciona con la Unidad 2 del curso. No necesitas memorizar el código: puedes seguir el flujo y explicar cada parte con tus palabras.

## 1. ¿Qué hace el proyecto?

Es un sistema para administrar tickets de soporte. Un ticket es una solicitud de ayuda, por ejemplo: “no funciona la impresora”. Se puede ver el listado, registrar tickets, consultar su detalle, editarlos, eliminarlos y descargar la lista como CSV.

La diferencia principal frente a una página hecha solo con HTML es que ahora hay un programa Java ejecutándose en un servidor. Ese programa recibe lo que pide el navegador, procesa los tickets y devuelve una página ya armada.

**Una forma sencilla de presentarlo:**

> “Nuestro proyecto es un sistema de tickets de soporte. Integramos Spring Boot y Spring Web para procesar las solicitudes en Java, y Thymeleaf para mostrar los datos en páginas HTML. Así podemos registrar y administrar tickets desde el navegador.”

## 2. Mapa rápido: qué ocurre cuando usamos la aplicación

Piensa en un restaurante:

1. **El navegador es el cliente:** pide una página o envía un formulario.
2. **El controlador es quien recibe el pedido:** reconoce la dirección y decide qué hacer.
3. **El servicio hace el trabajo:** busca, guarda, modifica o elimina tickets.
4. **El modelo es la ficha del ticket:** define qué datos tiene.
5. **Thymeleaf prepara la página:** coloca los datos del ticket dentro del HTML.
6. **El navegador muestra la respuesta.**

En versión corta:

```text
Navegador -> Controlador -> Servicio -> datos del ticket
Navegador <- página HTML generada por Thymeleaf <- Controlador
```

## 3. Temas del sílabo y dónde aparecen

### Semana 5: backend, frameworks y Spring Boot

**Backend**, dicho fácil, es la parte que trabaja detrás de la página. Recibe solicitudes, aplica reglas y prepara respuestas. En este proyecto esa parte está escrita en Java.

**Framework** es una herramienta que ya trae piezas preparadas para construir aplicaciones. En vez de programar desde cero cómo recibir cada solicitud web, Spring ofrece controladores, rutas y componentes.

**Spring Boot** facilita configurar y arrancar Spring. La anotación `@SpringBootApplication` marca la clase principal en [TicketManagementApplication.java, línea 6](../src/main/java/com/example/ticketapp/TicketManagementApplication.java#L6). El arranque de la aplicación está en [TicketManagementApplication.java, línea 9](../src/main/java/com/example/ticketapp/TicketManagementApplication.java#L9).

Las dependencias que hacen posible usar estas herramientas se declaran en `pom.xml`:

- [pom.xml, línea 9](../pom.xml#L9): indica que el proyecto usa Spring Boot.
- [pom.xml, línea 21](../pom.xml#L21): selecciona Java 17.
- [pom.xml, línea 27](../pom.xml#L27): agrega Spring Web.
- [pom.xml, línea 31](../pom.xml#L31): agrega Thymeleaf.
- [pom.xml, línea 35](../pom.xml#L35): agrega validación de formularios.

**Qué puedes decir:**

> “Spring Boot nos ayuda a iniciar y configurar la aplicación Java. Maven descarga y administra las herramientas que declaramos en el archivo pom.xml.”

### Semana 6: Spring Web

Spring Web conecta las direcciones que visita el navegador con métodos Java. Esa conexión se hace en [TicketController.java, línea 14](../src/main/java/com/example/ticketapp/controller/TicketController.java#L14), donde `@Controller` identifica al controlador.

Una **ruta** es una dirección de la aplicación. Por ejemplo:

- [TicketController.java, línea 22](../src/main/java/com/example/ticketapp/controller/TicketController.java#L22): `GET /` abre el panel principal.
- [TicketController.java, línea 54](../src/main/java/com/example/ticketapp/controller/TicketController.java#L54): `GET /tickets` abre el listado.
- [TicketController.java, línea 61](../src/main/java/com/example/ticketapp/controller/TicketController.java#L61): `GET /tickets/new` abre el formulario vacío.
- [TicketController.java, línea 69](../src/main/java/com/example/ticketapp/controller/TicketController.java#L69): `GET /tickets/{id}` consulta el detalle de un ticket.
- [TicketController.java, línea 89](../src/main/java/com/example/ticketapp/controller/TicketController.java#L89): `POST /tickets` recibe el formulario para crear o actualizar.
- [TicketController.java, línea 111](../src/main/java/com/example/ticketapp/controller/TicketController.java#L111): `POST /tickets/delete/{id}` elimina un ticket.
- [TicketController.java, línea 31](../src/main/java/com/example/ticketapp/controller/TicketController.java#L31): `GET /tickets/download` prepara la descarga CSV.

**GET** normalmente pide o consulta información. **POST** normalmente envía información o una acción, por ejemplo guardar o eliminar.

Por ejemplo, el método del panel obtiene los tickets y los conteos y los agrega al modelo en [TicketController.java, línea 24](../src/main/java/com/example/ticketapp/controller/TicketController.java#L24). Después selecciona la plantilla `dashboard` en [TicketController.java, línea 28](../src/main/java/com/example/ticketapp/controller/TicketController.java#L28).

**Qué puedes decir:**

> “Spring Web recibe la dirección y el tipo de solicitud. El controlador decide qué operación llamar y qué página devolver.”

### Semana 7: Thymeleaf

Thymeleaf es una herramienta que permite usar una plantilla HTML y rellenarla con los datos que Java le entrega. Por eso las páginas siguen siendo HTML, pero pueden mostrar tickets reales que recibió el servidor.

En el listado, `th:each` repite una fila por cada ticket en [tickets.html, línea 90](../src/main/resources/templates/tickets.html#L90). `th:text` coloca el título dentro de la página en [tickets.html, línea 93](../src/main/resources/templates/tickets.html#L93). El enlace al detalle se genera con `th:href` en esa misma línea.

En el formulario:

- [ticket-form.html, línea 30](../src/main/resources/templates/ticket-form.html#L30): `th:action` indica a qué ruta se envía el formulario y `th:object` lo conecta con el ticket.
- [ticket-form.html, línea 35](../src/main/resources/templates/ticket-form.html#L35): `th:field` conecta el campo del título con la propiedad `title` del objeto Java.
- [ticket-form.html, línea 36](../src/main/resources/templates/ticket-form.html#L36): `th:if` y `th:errors` muestran el mensaje cuando el título no pasa la validación.

**Qué puedes decir:**

> “Thymeleaf toma la plantilla HTML y reemplaza sus expresiones por los datos del ticket. También conecta los campos del formulario con el objeto Java.”

### Semana 8: integración de Spring Web y Thymeleaf

Esta es la parte que junta todo. Al guardar un ticket:

1. La persona escribe el formulario HTML.
2. Thymeleaf envía sus campos al controlador.
3. El controlador recibe el objeto en [TicketController.java, línea 90](../src/main/java/com/example/ticketapp/controller/TicketController.java#L90).
4. Spring revisa la validación. Si hay errores, el controlador vuelve al formulario en [TicketController.java, línea 96](../src/main/java/com/example/ticketapp/controller/TicketController.java#L96).
5. Si los datos están bien, el controlador pide al servicio que guarde el ticket en [TicketController.java, línea 107](../src/main/java/com/example/ticketapp/controller/TicketController.java#L107).
6. El navegador vuelve al listado y Thymeleaf muestra los datos.

**Qué puedes decir:**

> “La integración ocurre porque Spring Web recibe y procesa el formulario, y Thymeleaf presenta el formulario y luego muestra los datos actualizados.”

## 4. ¿Qué hace cada clase?

### `Ticket`: los datos de una solicitud

Está en [Ticket.java](../src/main/java/com/example/ticketapp/model/Ticket.java). La clase representa una ficha de soporte con identificador, título, descripción, solicitante, prioridad y estado. Los campos aparecen desde [Ticket.java, línea 7](../src/main/java/com/example/ticketapp/model/Ticket.java#L7).

También contiene reglas de validación:

- [Ticket.java, línea 9](../src/main/java/com/example/ticketapp/model/Ticket.java#L9): el título no puede quedar vacío.
- [Ticket.java, línea 10](../src/main/java/com/example/ticketapp/model/Ticket.java#L10): el título necesita al menos 5 caracteres.
- [Ticket.java, línea 13](../src/main/java/com/example/ticketapp/model/Ticket.java#L13): la descripción no puede quedar vacía.
- [Ticket.java, línea 14](../src/main/java/com/example/ticketapp/model/Ticket.java#L14): la descripción necesita al menos 10 caracteres.
- [Ticket.java, línea 17](../src/main/java/com/example/ticketapp/model/Ticket.java#L17): el solicitante no puede quedar vacío.

### `TicketService`: operaciones con los tickets

Está en [TicketService.java](../src/main/java/com/example/ticketapp/service/TicketService.java). `@Service`, en [TicketService.java, línea 10](../src/main/java/com/example/ticketapp/service/TicketService.java#L10), marca la clase como servicio de Spring.

- Los tickets de ejemplo se crean en [TicketService.java, línea 15](../src/main/java/com/example/ticketapp/service/TicketService.java#L15).
- La búsqueda por identificador comienza en [TicketService.java, línea 25](../src/main/java/com/example/ticketapp/service/TicketService.java#L25).
- Guardar o actualizar comienza en [TicketService.java, línea 32](../src/main/java/com/example/ticketapp/service/TicketService.java#L32).
- Eliminar comienza en [TicketService.java, línea 47](../src/main/java/com/example/ticketapp/service/TicketService.java#L47).
- Contar tickets por estado comienza en [TicketService.java, línea 51](../src/main/java/com/example/ticketapp/service/TicketService.java#L51).

Los tickets se guardan en una lista temporal en memoria, declarada en [TicketService.java, línea 12](../src/main/java/com/example/ticketapp/service/TicketService.java#L12). Esto significa que **no se guardan permanentemente**: al apagar o reiniciar la aplicación, los cambios se pierden.

### `TicketController`: recibe las solicitudes

Está en [TicketController.java](../src/main/java/com/example/ticketapp/controller/TicketController.java). Aquí están las rutas y el flujo que conecta las páginas con el servicio.

Por ejemplo, `@PathVariable` permite recibir el número del ticket que aparece en la dirección. Se usa para buscarlo en [TicketController.java, línea 70](../src/main/java/com/example/ticketapp/controller/TicketController.java#L70).

### Plantillas: las páginas que ve el usuario

Las cuatro plantillas están en `src/main/resources/templates`:

- `dashboard.html`: resumen y conteos.
- `tickets.html`: listado y acciones.
- `ticket-form.html`: formulario para crear o editar.
- `ticket-detail.html`: detalle de una solicitud.

La confirmación del navegador antes de borrar aparece en [tickets.html, línea 105](../src/main/resources/templates/tickets.html#L105).

## 5. Glosario sin vueltas

- **Backend:** programa que trabaja en el servidor y procesa solicitudes. En este proyecto es Java con Spring.
- **Frontend:** pantalla con la que interactúa la persona. Aquí son las páginas HTML y formularios.
- **Framework:** conjunto de herramientas y reglas que evita construir todo desde cero.
- **Spring:** framework de Java usado para crear la aplicación.
- **Spring Boot:** forma más sencilla de configurar e iniciar una aplicación Spring.
- **Spring Web:** parte de Spring que atiende solicitudes web y define rutas.
- **Thymeleaf:** herramienta que inserta datos en páginas HTML desde el servidor.
- **Ruta o endpoint:** dirección que lleva a una función del sistema, como `/tickets`.
- **Controlador:** clase que recibe la solicitud y decide qué operación y respuesta corresponden.
- **Servicio:** clase que realiza las operaciones con los tickets.
- **Modelo:** objeto que representa los datos; aquí, un ticket.
- **Plantilla:** archivo HTML que Thymeleaf completa con datos.
- **Validación:** reglas para rechazar datos vacíos o demasiado cortos.
- **Maven:** herramienta que descarga las dependencias y ejecuta tareas del proyecto.
- **MVC:** forma de organizar el código separando modelo, vista y controlador.

## 6. Guion corto para mostrar el sistema

1. Inicia la aplicación con `mvn spring-boot:run` y abre `http://localhost:8080`.
2. En el panel, explica que los conteos vienen del controlador y del servicio.
3. Abre el listado y entra al detalle de un ticket.
4. Crea un ticket. Para mostrar la validación, intenta enviar un título corto o una descripción vacía.
5. Edita el ticket y cambia su estado.
6. Elimínalo si corresponde y muestra la descarga CSV.

**Cierre posible:**

> “Con este proyecto aplicamos Spring Boot para iniciar la aplicación, Spring Web para procesar rutas y formularios, y Thymeleaf para generar las páginas con los datos. La información se conserva solo mientras la aplicación está encendida porque todavía no usamos una base de datos.”

## 7. Preguntas que podrían hacerte

**¿Por qué se usa Spring Boot?**

Para iniciar y configurar la aplicación Spring con menos configuración manual.

**¿Cuál es la diferencia entre el controlador y el servicio?**

El controlador recibe la solicitud web. El servicio realiza la operación con los tickets.

**¿Qué hace Thymeleaf?**

Coloca los datos que Java entrega dentro de las plantillas HTML y conecta campos del formulario con el objeto `Ticket`.

**¿Dónde se guardan los tickets?**

En una lista en memoria dentro de `TicketService`. No hay base de datos, por eso los cambios se pierden al reiniciar.

**¿El sistema usa una API REST?**

No. El controlador devuelve páginas HTML renderizadas por Thymeleaf. La descarga CSV es una respuesta de archivo, pero no se implementó una API REST para una aplicación frontend separada.

## 8. Validación actual

Las pruebas automatizadas están en [TicketControllerTest.java](../src/test/java/com/example/ticketapp/TicketControllerTest.java). Una prueba verifica que cargue el panel en [TicketControllerTest.java, línea 22](../src/test/java/com/example/ticketapp/TicketControllerTest.java#L22); otra verifica la descarga CSV en [TicketControllerTest.java, línea 29](../src/test/java/com/example/ticketapp/TicketControllerTest.java#L29). La ejecución de `mvn test` pasó con 2 pruebas, pero estas pruebas no cubren todas las operaciones del sistema.

> Nota: `docs/informe.md` conserva una descripción de una versión anterior basada en HTML, CSS y JavaScript. Para explicar la versión Spring actual, usa esta guía y el README principal.
