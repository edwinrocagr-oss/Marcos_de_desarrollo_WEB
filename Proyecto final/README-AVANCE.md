# Sistema de Gestión de Tickets

Aplicación web académica para registrar y administrar incidencias de soporte técnico. La versión actual usa Java, Spring Boot, Spring Web y Thymeleaf: el servidor procesa las solicitudes y genera las páginas HTML con los datos de los tickets.

## Tecnologías

- Java 17
- Spring Boot 3.3.3
- Spring Web
- Spring Data JPA y Hibernate
- PostgreSQL JDBC Driver
- Thymeleaf
- Jakarta Bean Validation
- Maven
- Bootstrap y HTML

Las dependencias y versiones principales están definidas en `pom.xml`.

## Funcionalidades implementadas

- Panel con el total de tickets y conteos por estado.
- Listado, detalle, creación, edición y eliminación de tickets.
- Búsqueda por título, solicitante, descripción o categoría, sin distinguir mayúsculas de minúsculas.
- Persistencia de tickets y categorías en PostgreSQL mediante JPA/Hibernate.
- Relación entre tickets y categorías: cada ticket pertenece a una categoría.
- Validación de título, descripción, solicitante, prioridad y categoría con mensajes en el formulario.
- Asignación inicial del estado `Abierto`; al editar se puede cambiar el estado.
- Descarga de los tickets actuales en formato CSV.
- 30 tickets de demostración disponibles para probar búsqueda y paginación; al iniciar se agregan los que falten, sin duplicar registros existentes.
- Listado paginado de 10 tickets por página, también al filtrar resultados.
- Interfaz adaptable a móviles con navegación consistente, panel de resumen, formularios y ficha de detalle.

## Rutas principales

| Método | Ruta | Función |
|---|---|---|
| `GET` | `/` | Muestra el panel. |
| `GET` | `/tickets` | Muestra el listado. |
| `GET` | `/tickets?q=texto` | Busca coincidencias en título, solicitante, descripción y categoría. |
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
├── config/DemoDataInitializer.java   # Categorías y tickets iniciales
├── controller/TicketController.java  # Rutas, formularios y validación
├── dto/TicketForm.java               # Datos del formulario y reglas
├── model/Category.java               # Entidad de categorías
├── model/Ticket.java                 # Entidad con relación a categoría
├── repository/                       # Repositorios Spring Data JPA
└── service/TicketService.java        # Operaciones de negocio y persistencia

src/main/resources/
├── application.properties
├── static/css/app.css               # Estilos compartidos y adaptables
└── templates/
    ├── dashboard.html
    ├── tickets.html
    ├── ticket-form.html
    └── ticket-detail.html

src/test/java/com/example/ticketapp/
└── TicketControllerTest.java

src/test/resources/
└── application.properties            # Base PostgreSQL separada para las pruebas
```

## Relación con la Unidad 2: Introducción a Spring

| Semana | Tema del sílabo | Evidencia en el proyecto |
|---|---|---|
| 5 | Backend, frameworks y Spring Boot | El backend está escrito en Java. Spring Boot configura e inicia la aplicación desde `TicketManagementApplication`; `pom.xml` declara Spring Web, Thymeleaf y la validación. |
| 6 | Spring Web | `TicketController` recibe solicitudes HTTP con `@GetMapping` y `@PostMapping`, obtiene datos del servicio y selecciona la vista que debe responder. |
| 7 | Thymeleaf | Las plantillas usan expresiones `th:text`, `th:each`, `th:href`, `th:action`, `th:object` y `th:field` para mostrar datos, generar enlaces y enlazar formularios. |
| 8 | Integración de Spring Web y Thymeleaf | El controlador prepara el modelo, Thymeleaf renderiza la página, el formulario envía cambios al backend y la vista se vuelve a mostrar con el resultado o los errores de validación. |

La aplicación renderiza HTML en el servidor. Aunque el sílabo describe la construcción de un sitio estático, este proyecto integra formularios y procesamiento en el backend, por lo que el resultado es dinámico.

## Relación con la Unidad 3: Spring con bases de datos

| Semana | Tema del sílabo | Evidencia en el proyecto |
|---|---|---|
| 9 | ORM, Hibernate, Spring Data y configuración PostgreSQL | Las dependencias JPA y el driver PostgreSQL están en `pom.xml`; `application.properties` configura la conexión. Hibernate crea o actualiza las tablas según las entidades. |
| 10 | JPA y operaciones CRUD | `Ticket` y `Category` son entidades. `TicketRepository` y `CategoryRepository` extienden `JpaRepository`; `TicketService` usa sus métodos para listar, buscar, guardar, actualizar y eliminar. |
| 11 | Relaciones, restricciones y Spring Validation | `Ticket` tiene una relación `@ManyToOne` obligatoria con `Category`. `TicketForm` declara restricciones; `TicketController` activa la validación con `@Valid` y Thymeleaf muestra los errores. |
| 12 | Integración de JPA, Hibernate y Spring Web | Los formularios Thymeleaf envían datos al controlador; el servicio los convierte en entidades, Spring Data los persiste en PostgreSQL y la vista presenta los registros guardados. |

### Glosario de la Unidad 3

- **Base de datos:** almacenamiento persistente. A diferencia de la lista temporal anterior, PostgreSQL conserva los tickets al reiniciar la aplicación.
- **ORM:** técnica que relaciona objetos Java con tablas de una base de datos.
- **JPA:** especificación de Java para mapear entidades y realizar operaciones de persistencia.
- **Hibernate:** implementación de JPA utilizada por Spring Boot para crear consultas y mapear entidades.
- **Spring Data JPA:** genera operaciones comunes de base de datos a partir de interfaces repositorio.
- **Entidad:** clase Java que representa una tabla; aquí, `Ticket` y `Category`.
- **Repositorio:** interfaz para consultar y modificar entidades; extiende `JpaRepository`.
- **Relación `@ManyToOne`:** muchos tickets pueden apuntar a una categoría.
- **DTO:** objeto que transporta los datos del formulario y sus reglas de validación; aquí es `TicketForm`.
- **Spring Validation:** valida los datos recibidos con anotaciones como `@NotBlank`, `@NotNull` y `@Size`.
- **CRUD:** crear, leer, actualizar y eliminar registros.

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

Requisitos: JDK 17, Maven y PostgreSQL instalados. Inicia el servicio PostgreSQL antes de ejecutar la aplicación.

Crear dos bases de datos una sola vez desde pgAdmin o `psql`:

```sql
CREATE DATABASE ticket_management;
CREATE DATABASE ticket_management_test;
```

La aplicación usa el usuario `postgres` por defecto. Desde una terminal PowerShell abierta en la carpeta del proyecto, ingresa la contraseña solo en la sesión actual:

```powershell
$env:DB_PASSWORD = Read-Host "Contraseña de PostgreSQL"
mvn spring-boot:run
```

No guardes la contraseña real en el repositorio. La URL de ejecución predeterminada apunta a `localhost:5432/ticket_management`; las pruebas usan `ticket_management_test`. Si usas otro puerto o nombre, define `DB_URL` o `TEST_DB_URL`. La aplicación usa el puerto 8081 para evitar el Apache local que ocupa el 8080; puedes cambiarlo con `SERVER_PORT`.

Desde esta carpeta, ejecutar las pruebas:

```bash
mvn test
```

Al ejecutar `mvn spring-boot:run` con la contraseña configurada, abrir [http://localhost:8081](http://localhost:8081).

La configuración del puerto está en `src/main/resources/application.properties`.

## Alcance y limitaciones

- La aplicación y las pruebas usan PostgreSQL. Las pruebas apuntan a una base separada (`ticket_management_test`) y usan `ddl-auto=create-drop`, que crea el esquema al iniciar las pruebas y lo elimina al terminar.
- No se implementó inicio de sesión ni una API REST independiente; el flujo principal devuelve páginas Thymeleaf.
- Hibernate usa `ddl-auto=update` para actualizar el esquema durante el desarrollo. Para producción se recomienda administrar cambios con migraciones.

## Verificación

Verificación realizada contra PostgreSQL 18 local: 7 pruebas, 0 fallos y 0 errores. Se cubren panel, lista, exportación, creación, edición, eliminación y validación de datos. Las pruebas usan la base separada `ticket_management_test`.