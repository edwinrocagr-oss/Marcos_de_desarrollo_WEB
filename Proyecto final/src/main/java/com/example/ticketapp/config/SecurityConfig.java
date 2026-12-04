package com.example.ticketapp.config;

import com.example.ticketapp.security.*;
import com.example.ticketapp.repository.*;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(AppUserRepository repo) {
        return name -> repo.findByUsername(name)
                .map(u -> User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .disabled(!u.isActive()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    @Order(1)
    SecurityFilterChain api(HttpSecurity h, JwtService jwt, UserDetailsService users) throws Exception {
        return h.securityMatcher("/api/**").csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint((q, r, x) -> r.sendError(401)))
                .authorizeHttpRequests(a -> a.requestMatchers("/api/auth/login")
                .permitAll()
                .anyRequest()
                .authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwt, users), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    SecurityFilterChain web(HttpSecurity h) throws Exception {
        return h
        .authorizeHttpRequests(a -> a .requestMatchers("/login", "/register", "/css/**", "/js/**", "/error")
                .permitAll()
        .requestMatchers("/admin/**", "/tickets/edit/**", "/tickets/delete/**", "/tickets/download")
                .hasRole("ADMIN")
        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true)
        .permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?logout")).build();
    }
}