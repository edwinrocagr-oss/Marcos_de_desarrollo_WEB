package com.example.ticketapp.config;

import com.example.ticketapp.model.AppUser;
import com.example.ticketapp.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserInitializer {
    @Bean
    CommandLineRunner initializeUsers(AppUserRepository repository, PasswordEncoder encoder,
            @Value("${APP_ADMIN_PASSWORD:AdminDemo2026!}") String admin,
            @Value("${APP_VIEWER_PASSWORD:Consulta2026!}") String viewer) {
        return args -> {
            if (repository.findByUsername("admin").isEmpty())
                repository.save(new AppUser("admin", encoder.encode(admin), AppUser.Role.ADMIN));
            if (repository.findByUsername("consulta").isEmpty())
                repository.save(new AppUser("consulta", encoder.encode(viewer), AppUser.Role.VIEWER));
        };
    }
}
