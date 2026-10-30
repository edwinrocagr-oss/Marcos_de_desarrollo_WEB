package com.example.ticketapp.config;

import com.example.ticketapp.model.Category;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.repository.CategoryRepository;
import com.example.ticketapp.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
public class DemoDataInitializer {
    @Bean
    CommandLineRunner initializeDemoData(CategoryRepository categoryRepository, TicketRepository ticketRepository) {
        return args -> {
            List<Category> categories = new ArrayList<>(categoryRepository.findAllByOrderByNameAsc());
            for (String categoryName : List.of("Hardware", "Software", "Accesos")) {
                if (categories.stream().noneMatch(category -> category.getName().equals(categoryName))) {
                    categories.add(categoryRepository.save(new Category(categoryName)));
                }
            }

            Map<String, Category> categoryByName = categories.stream()
                    .collect(Collectors.toMap(Category::getName, Function.identity()));
            List<Ticket> demoTickets = List.of(
                    new Ticket("No funciona la impresora", "La impresora del laboratorio 3 no responde y no imprime documentos.", "María Torres", "Alta", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Correo corporativo", "Problemas para iniciar sesión en el correo institucional.", "Carlos Mendoza", "Media", "En progreso", categoryByName.get("Software")),
                    new Ticket("Solicitud de acceso", "Necesito acceso a la carpeta compartida del área administrativa.", "Ana Rojas", "Baja", "Cerrado", categoryByName.get("Accesos")),
                    new Ticket("Monitor sin señal", "El monitor del puesto 12 no detecta señal al encender el equipo.", "Luis Paredes", "Alta", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Instalación de software", "Solicito instalar el editor de código aprobado para el curso.", "Valeria Cruz", "Media", "En progreso", categoryByName.get("Software")),
                    new Ticket("Restablecer contraseña", "No puedo ingresar al portal académico y necesito recuperar mi contraseña.", "Diego Flores", "Alta", "Abierto", categoryByName.get("Accesos")),
                    new Ticket("Teclado con fallas", "Varias teclas del teclado del laboratorio 2 no responden.", "Lucía Vargas", "Media", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Aplicación se cierra", "El sistema de inventario se cierra al intentar guardar un registro.", "Jorge Salas", "Alta", "En progreso", categoryByName.get("Software")),
                    new Ticket("Acceso a plataforma", "Solicito habilitar mi cuenta para acceder a la plataforma de cursos.", "Camila León", "Media", "Cerrado", categoryByName.get("Accesos")),
                    new Ticket("Equipo lento", "La computadora del aula 204 tarda varios minutos en iniciar.", "Andrés Vega", "Media", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Actualización del navegador", "El navegador instalado no permite utilizar las herramientas del curso.", "Daniela Soto", "Baja", "En progreso", categoryByName.get("Software")),
                    new Ticket("Permiso para carpeta", "El equipo de proyecto requiere permiso de lectura en la carpeta compartida.", "Mateo Ruiz", "Media", "Abierto", categoryByName.get("Accesos")),
                    new Ticket("Ratón desconectado", "El ratón del puesto 8 pierde conexión durante el uso.", "Sofía Díaz", "Baja", "Cerrado", categoryByName.get("Hardware")),
                    new Ticket("Error al abrir documento", "La suite ofimática muestra un error al abrir archivos de hojas de cálculo.", "Pablo Núñez", "Media", "En progreso", categoryByName.get("Software")),
                    new Ticket("Cuenta bloqueada", "Mi cuenta quedó bloqueada después de varios intentos de inicio de sesión.", "Elena Castro", "Alta", "Abierto", categoryByName.get("Accesos")),
                    new Ticket("Cable de red dañado", "El cable de red del escritorio 15 está flojo y se desconecta.", "Bruno Herrera", "Media", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Error en sistema de notas", "No se muestran las calificaciones del ciclo actual en el sistema.", "Paola Medina", "Alta", "En progreso", categoryByName.get("Software")),
                    new Ticket("Habilitar cuenta institucional", "Necesito habilitar mi cuenta institucional para recibir comunicaciones.", "Renato Silva", "Baja", "Cerrado", categoryByName.get("Accesos")),
                    new Ticket("Batería de laptop", "La batería del equipo asignado no mantiene la carga.", "Gabriela Ponce", "Media", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Antivirus desactualizado", "El antivirus informa que sus definiciones están desactualizadas.", "Óscar Ramos", "Alta", "En progreso", categoryByName.get("Software")),
                    new Ticket("Acceso a videoconferencias", "Solicito permiso para programar reuniones en la cuenta institucional.", "Teresa Aguilar", "Baja", "Abierto", categoryByName.get("Accesos")),
                    new Ticket("Proyector no enciende", "El proyector del aula 105 no enciende con el control remoto.", "Hugo Campos", "Alta", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("No carga el aula virtual", "La página del aula virtual queda en blanco después de iniciar sesión.", "Mónica Reyes", "Alta", "En progreso", categoryByName.get("Software")),
                    new Ticket("Permiso de impresión", "Solicito acceso a la impresora de red del área académica.", "Iván Cabrera", "Baja", "Cerrado", categoryByName.get("Accesos")),
                    new Ticket("Disco con poco espacio", "El equipo muestra una alerta de almacenamiento casi lleno.", "Nadia Romero", "Media", "Abierto", categoryByName.get("Hardware")),
                    new Ticket("Error al actualizar aplicación", "La aplicación de asistencia falla al instalar la última actualización.", "Felipe Ortiz", "Media", "En progreso", categoryByName.get("Software")),
                    new Ticket("Acceso a sistema de biblioteca", "Necesito que habiliten mi usuario en el catálogo de biblioteca.", "Rosa Espinoza", "Baja", "Abierto", categoryByName.get("Accesos")),
                    new Ticket("Audífonos sin audio", "Los audífonos del equipo de atención no reproducen sonido.", "Kevin Chávez", "Baja", "Cerrado", categoryByName.get("Hardware")),
                    new Ticket("Correo no sincroniza", "Los mensajes nuevos no aparecen en el cliente de correo instalado.", "Patricia Lozano", "Media", "Abierto", categoryByName.get("Software")),
                    new Ticket("Renovar permiso de VPN", "El acceso remoto expiró y necesito conectarme para trabajar desde casa.", "Esteban Núñez", "Alta", "En progreso", categoryByName.get("Accesos"))
            );

            Set<String> existingTitles = ticketRepository.findAll().stream()
                    .map(Ticket::getTitle)
                    .collect(Collectors.toCollection(HashSet::new));
            List<Ticket> missingTickets = demoTickets.stream()
                    .filter(ticket -> existingTitles.add(ticket.getTitle()))
                    .toList();
            if (!missingTickets.isEmpty()) {
                ticketRepository.saveAll(missingTickets);
            }
        };
    }
}