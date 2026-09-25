# Sistema de Gestión de Tickets con Spring Boot y Thymeleaf

## 1. Información general
El presente proyecto consiste en el desarrollo de un sistema de gestión de tickets para soporte técnico, aplicando conceptos del curso de Marcos de Desarrollo Web. La solución se implementó utilizando Bootstrap para la interfaz y Spring Boot con Thymeleaf para la lógica del backend y la renderización dinámica de vistas.

La aplicación permite gestionar incidencias de servicio, registrar nuevas solicitudes y seguir el estado de cada caso mediante un panel de control. El proyecto se diseñó con enfoque académico y busca evidenciar la integración de herramientas de frontend y backend según el sílabo del curso.

## 2. Objetivo del proyecto
El objetivo principal fue desarrollar una aplicación web funcional para la administración de tickets, incorporando elementos del desarrollo web moderno y demostrando la integración de:
- Bootstrap para diseño responsivo y componentes visuales
- Spring Boot para la arquitectura del backend
- Thymeleaf para la generación dinámica de páginas y formularios
- Java como lenguaje principal para la lógica de negocio

## 3. Justificación
Durante la primera etapa del proyecto, la solución se enfocaba principalmente en una interfaz estática con HTML, CSS y JavaScript. Si bien esa versión permitía simular la gestión de tickets, no reflejaba de manera completa el contenido curricular del curso, especialmente la Unidad 2 relacionada con Spring Web y Thymeleaf.

Por esta razón, se realizó una mejora significativa del flujo del sistema para pasar de una versión únicamente frontend a una aplicación web con estructura MVC, más cercana a una solución real y adecuada para la segunda presentación.

## 4. Tecnologías utilizadas
- Java
- Spring Boot 3.3.3
- Spring Web
- Thymeleaf
- Bootstrap 5
- Maven
- HTML5
- CSS3

## 5. Arquitectura propuesta
La solución se diseñó bajo una arquitectura MVC con los siguientes componentes:
- Modelo: clase Ticket
- Vista: templates HTML con Thymeleaf
- Controlador: TicketController
- Servicio: TicketService

Este enfoque permite separar responsabilidades y facilita el mantenimiento del sistema, además de cumplir con los principios básicos del desarrollo web moderno.

## 6. Funcionalidades implementadas
La aplicación incluye las siguientes funcionalidades:
- Dashboard con indicadores generales
- Visualización del número total de tickets
- Conteo de tickets abiertos, en progreso y cerrados
- Listado de incidencias
- Registro de nuevos tickets
- Edición de tickets existentes
- Eliminación de tickets
- Consulta de detalle de cada registro
- Validación de formularios con mensajes de error

## 7. Flujo de uso
1. El usuario ingresa al dashboard principal.
2. Visualiza un resumen de la actividad del sistema.
3. Accede a la sección de tickets.
4. Registra una nueva incidencia o edita una existente.
5. Se procesa la solicitud desde el backend.
6. La vista se actualiza con Thymeleaf y muestra los cambios en la interfaz.

## 8. Estructura del proyecto
```text
Proyecto final/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/ticketapp/
│   │   │       ├── TicketManagementApplication.java
│   │   │       ├── controller/
│   │   │       ├── model/
│   │   │       └── service/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── templates/
│   │           ├── dashboard.html
│   │           ├── tickets.html
│   │           ├── ticket-form.html
│   │           └── ticket-detail.html
│   └── test/
│       └── java/com/example/ticketapp/TicketControllerTest.java
└── target/
```

## 9. Ejecución del proyecto
Requisitos:
- Java instalado
- Maven instalado

Pasos para ejecutar:
```bash
mvn test
mvn spring-boot:run
```

Luego abrir la siguiente URL en el navegador:
```text
http://localhost:8080
```

## 10. Fragmentos de código relevantes

### 10.1 Controlador principal
El siguiente fragmento muestra la lógica del controlador web, donde se definen las rutas para mostrar el dashboard, listar tickets y registrar cambios.

```java
@Controller
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("tickets", ticketService.getAllTickets());
        model.addAttribute("totalTickets", ticketService.getAllTickets().size());
        model.addAttribute("openTickets", ticketService.countByStatus("Abierto"));
        model.addAttribute("closedTickets", ticketService.countByStatus("Cerrado"));
        return "dashboard";
    }

    @PostMapping("/tickets")
    public String saveTicket(@Valid @ModelAttribute("ticket") Ticket ticket, BindingResult result) {
        if (result.hasErrors()) {
            return "ticket-form";
        }

        ticketService.save(ticket);
        return "redirect:/tickets";
    }
}
```

Explicación:
- La anotación `@Controller` indica que esta clase maneja peticiones HTTP.
- `@GetMapping("/")` carga la vista del dashboard.
- `@PostMapping("/tickets")` recibe un formulario y guarda el registro.
- `Model` permite enviar datos desde Java a la vista de Thymeleaf.

### 10.2 Servicio de negocio
La lógica de gestión de tickets se encapsula en un servicio para mantener la aplicación ordenada y fácil de escalar.

```java
@Service
public class TicketService {
    private final List<Ticket> tickets = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public TicketService() {
        tickets.add(new Ticket(sequence.getAndIncrement(), "No funciona la impresora", "La impresora del laboratorio 3 no responde y no imprime documentos.", "María", "Alta", "Abierto"));
        tickets.add(new Ticket(sequence.getAndIncrement(), "Correo corporativo", "Problemas para iniciar sesión en el correo institucional.", "Carlos", "Media", "En progreso"));
    }

    public List<Ticket> getAllTickets() {
        return tickets;
    }

    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            ticket.setId(sequence.getAndIncrement());
            tickets.add(ticket);
        }
        return ticket;
    }
}
```

Explicación:
- `@Service` marca esta clase como componente de negocio.
- Se usa una lista en memoria para almacenar los tickets durante la ejecución.
- `AtomicLong` permite generar identificadores únicos.
- La lógica del servicio centraliza la gestión de registros, evitando mezclar negocio con vista.

### 10.3 Vista con Thymeleaf
La siguiente parte muestra cómo se genera un formulario usando Thymeleaf y enlaces dinámicos.

```html
<form th:action="@{/tickets}" th:object="${ticket}" method="post">
    <input type="hidden" th:field="*{id}" />

    <div class="mb-3">
        <label class="form-label">Título</label>
        <input type="text" class="form-control" th:field="*{title}" required minlength="5" />
    </div>

    <div class="mb-3">
        <label class="form-label">Descripción</label>
        <textarea class="form-control" rows="4" th:field="*{description}" required minlength="10"></textarea>
    </div>

    <button type="submit" class="btn btn-primary">Guardar</button>
</form>
```

Explicación:
- `th:action` indica la ruta del controlador que recibirá el formulario.
- `th:object="${ticket}"` vincula el formulario con el objeto Java.
- `th:field` conecta los campos HTML con las propiedades del modelo.
- Thymeleaf facilita la construcción de formularios y la validación del contenido enviado.

## 11. Resultados obtenidos
Se logró una versión funcional del sistema que cumple con el enfoque académico del curso, incorporando la parte de Spring Web y Thymeleaf que faltaba en la propuesta inicial. La aplicación presenta una interfaz más ordenada, mejor estructura interna y un flujo más realista de gestión de tickets.

Además, la solución ya fue verificada con pruebas automáticas y la compilación final tuvo resultado exitoso.

## 12. Verificación técnica
Se ejecutó la validación del proyecto con Maven y el resultado fue exitoso:

```bash
mvn test
```

Resultado verificado:
- 1 prueba ejecutada
- 0 fallos
- 0 errores
- BUILD SUCCESS

## 13. Conclusión
El proyecto representa una mejora significativa respecto a la primera versión, al pasar de una solución estática a una aplicación web dinámica con backend. Este cambio permite evidenciar mejor los conocimientos de frameworks frontend y backend vistos durante el curso, especialmente en la integración de Bootstrap, Spring Boot y Thymeleaf.

La implementación actual se presenta como una propuesta sólida, funcional y apropiada para la segunda entrega del proyecto final, con un enfoque técnico claro y una presentación visual adecuada para la evaluación académica.