# Sistema de Gestión de Tickets

Aplicación web académica para registrar y administrar incidencias de soporte técnico. La versión actual usa Java, Spring Boot, Spring Web y Thymeleaf: el servidor procesa las solicitudes y genera las páginas HTML con los datos de los tickets.

## Tecnologías

- Java 17
- Spring Boot 3.3.3
- Spring Web
- Thymeleaf
- Jakarta Bean Validation
- Maven
- Bootstrap y HTML

Las dependencias y versiones principales están definidas en `pom.xml`.

## Funcionalidades implementadas

- Panel con el total de tickets y conteos por estado.
- Listado, detalle, creación, edición y eliminación de tickets.
- Validación de título, descripción y solicitante con mensajes en el formulario.
- Asignación inicial del estado `Abierto`; al editar se puede cambiar el estado.
- Descarga de los tickets actuales en formato CSV.
- Datos de ejemplo cargados al iniciar la aplicación.

## Rutas principales

| Método | Ruta | Función |
|---|---|---|
| `GET` | `/` | Muestra el panel. |
| `GET` | `/tickets` | Muestra el listado. |
| `GET` | `/tickets/new` | Abre el formulario de creación. |
| `GET` | `/tickets/{id}` | Muestra el detalle de un ticket. |
| `GET` | `/tickets/edit/{id}` | Abre el formulario de edición. |
| `POST` | `/tickets` | Crea o actualiza un ticket. |
| `POST` | `/tickets/delete/{id}` | Elimina un ticket. |
| `GET` | `/tickets/download` | Descarga los datos como CSV. |

## Organización del código

```text
src/main/java/com/example/ticketapp/
├── TicketManagementApplication.java  # Inicio de Spring Boot
├── controller/TicketController.java  # Rutas y flujo web
├── model/Ticket.java                 # Datos y reglas de validación
└── service/TicketService.java        # Operaciones sobre tickets

src/main/resources/
├── application.properties
└── templates/
    ├── dashboard.html
    ├── tickets.html
    ├── ticket-form.html
    └── ticket-detail.html

src/test/java/com/example/ticketapp/
└── TicketControllerTest.java
```

## Relación con la Unidad 2: Introducción a Spring

| Semana | Tema del sílabo | Evidencia en el proyecto |
|---|---|---|
| 5 | Backend, frameworks y Spring Boot | El backend está escrito en Java. Spring Boot configura e inicia la aplicación desde `TicketManagementApplication`; `pom.xml` declara Spring Web, Thymeleaf y la validación. |
| 6 | Spring Web | `TicketController` recibe solicitudes HTTP con `@GetMapping` y `@PostMapping`, obtiene datos del servicio y selecciona la vista que debe responder. |
| 7 | Thymeleaf | Las plantillas usan expresiones `th:text`, `th:each`, `th:href`, `th:action`, `th:object` y `th:field` para mostrar datos, generar enlaces y enlazar formularios. |
| 8 | Integración de Spring Web y Thymeleaf | El controlador prepara el modelo, Thymeleaf renderiza la página, el formulario envía cambios al backend y la vista se vuelve a mostrar con el resultado o los errores de validación. |

La aplicación renderiza HTML en el servidor. Aunque el sílabo describe la construcción de un sitio estático, este proyecto integra formularios y procesamiento en el backend, por lo que el resultado es dinámico.

## Glosario del sílabo

- **Aplicación web:** programa al que se accede desde un navegador mediante solicitudes HTTP. Aquí permite consultar y gestionar tickets.
- **Frontend:** parte que ve y utiliza la persona. En este proyecto son las páginas HTML, sus estilos y formularios.
- **Backend:** parte que se ejecuta en el servidor y procesa solicitudes y datos. Aquí está implementado en Java con Spring.
- **Framework:** estructura de software que ofrece componentes y convenciones para desarrollar una aplicación. Spring proporciona mecanismos para organizar y ejecutar el backend.
- **Spring:** framework de Java utilizado para construir aplicaciones. En este proyecto gestiona componentes e integra la capa web.
- **Spring Boot:** herramienta de Spring que simplifica la configuración y el arranque de la aplicación, con dependencias declaradas en Maven.
- **Spring Web:** módulo usado para recibir solicitudes HTTP y definir rutas y controladores web.
- **Controlador (`@Controller`):** componente que conecta una ruta web con la lógica necesaria y la vista de respuesta.
- **Modelo:** objeto Java que representa los datos manejados por la aplicación. `Ticket` contiene identificador, título, descripción, solicitante, prioridad y estado.
- **Servicio (`@Service`):** componente que agrupa las operaciones de negocio. `TicketService` consulta, guarda, actualiza, cuenta y elimina tickets.
- **Vista:** plantilla que define el HTML presentado al usuario. Las vistas de este proyecto están en `src/main/resources/templates`.
- **Thymeleaf:** motor de plantillas que combina HTML con expresiones para insertar datos y enlazar formularios.
- **Modelo de vista (`Model`):** contenedor que el controlador utiliza para entregar datos a una plantilla.
- **Validación:** comprobación de los datos recibidos. `@Valid`, `@NotBlank` y `@Size` verifican los campos y permiten presentar errores.
- **Maven:** herramienta que administra dependencias y tareas de compilación y prueba mediante `pom.xml`.

## Ejecutar el proyecto

Requisitos: Java 17 o posterior y Maven instalados.

Desde esta carpeta, ejecutar las pruebas:

```bash
mvn test
```

Iniciar el servidor:

```bash
mvn spring-boot:run
```

Abrir [http://localhost:8080](http://localhost:8080).

La configuración del puerto está en `src/main/resources/application.properties`.

## Alcance y limitaciones

- Los tickets se guardan en una lista en memoria. Los cambios se pierden al detener o reiniciar la aplicación.
- No se configuró una base de datos, inicio de sesión ni API REST.
- Las pruebas actuales verifican la carga del panel y la descarga CSV; no cubren todas las operaciones de tickets.

## Verificación

`mvn test` se ejecutó correctamente: 2 pruebas, 0 fallos y 0 errores.