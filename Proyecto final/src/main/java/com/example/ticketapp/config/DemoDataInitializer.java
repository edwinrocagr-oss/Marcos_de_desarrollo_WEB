package com.example.ticketapp.config;

import com.example.ticketapp.model.Category;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.repository.CategoryRepository;
import com.example.ticketapp.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DemoDataInitializer {
    @Bean
    CommandLineRunner initializeDemoData(CategoryRepository categoryRepository, TicketRepository ticketRepository) {
        return args -> {
            if (categoryRepository.count() == 0) {
                categoryRepository.saveAllAndFlush(List.of(
                        new Category("Hardware"),
                        new Category("Software"),
                        new Category("Accesos")
                ));
            }

            if (ticketRepository.count() == 0) {
                Category hardware = categoryRepository.findAllByOrderByNameAsc().stream()
                        .filter(category -> category.getName().equals("Hardware"))
                        .findFirst()
                        .orElseThrow();
                Category software = categoryRepository.findAllByOrderByNameAsc().stream()
                        .filter(category -> category.getName().equals("Software"))
                        .findFirst()
                        .orElseThrow();
                Category access = categoryRepository.findAllByOrderByNameAsc().stream()
                        .filter(category -> category.getName().equals("Accesos"))
                        .findFirst()
                        .orElseThrow();

                ticketRepository.saveAll(List.of(
                        new Ticket("No funciona la impresora", "La impresora del laboratorio 3 no responde y no imprime documentos.", "María", "Alta", "Abierto", hardware),
                        new Ticket("Correo corporativo", "Problemas para iniciar sesión en el correo institucional.", "Carlos", "Media", "En progreso", software),
                        new Ticket("Solicitud de acceso", "Necesito acceso a la carpeta compartida del área administrativa.", "Ana", "Baja", "Cerrado", access)
                ));
            }
        };
    }
}