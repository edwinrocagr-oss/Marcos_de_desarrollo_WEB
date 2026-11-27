package com.example.ticketapp.controller;

import com.example.ticketapp.security.JwtService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@Controller
public class AuthController {
    private final UserDetailsService users;
    private final PasswordEncoder passwords;
    private final JwtService jwt;

    public AuthController(UserDetailsService u, PasswordEncoder p, JwtService j) {
        users = u;
        passwords = p;
        jwt = j;
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    record Credentials(String username, String password) {
    }

    @PostMapping("/api/auth/login")
    @ResponseBody
    Map<String, Object> token(@RequestBody Credentials c) {
        if (c.username() == null || c.password() == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        try {
            var u = users.loadUserByUsername(c.username());
            if (!u.isEnabled() || !passwords.matches(c.password(), u.getPassword()))
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            return Map.of("token", jwt.generate(u.getUsername()), "tokenType", "Bearer", "expiresIn", 3600);
        } catch (UsernameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}