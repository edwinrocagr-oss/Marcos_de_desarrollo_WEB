package com.example.ticketapp.config;

import com.example.ticketapp.model.Category;
import com.example.ticketapp.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
public class DemoDataInitializer {
    @Bean
    CommandLineRunner initializeCategories(CategoryRepository repo) {
        return args -> {
            for (String name : java.util.List.of("Hardware", "Software", "Accesos"))
                if (repo.findAll().stream().noneMatch(c -> c.getName().equals(name)))
                    repo.save(new Category(name));
        };
    }
}