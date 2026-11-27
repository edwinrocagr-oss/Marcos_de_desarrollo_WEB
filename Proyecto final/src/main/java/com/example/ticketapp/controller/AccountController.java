package com.example.ticketapp.controller;

import com.example.ticketapp.model.*;
import com.example.ticketapp.repository.*;
import com.example.ticketapp.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {
    private final AppUserRepository users;
    private final CategoryRepository categories;
    private final PasswordEncoder encoder;
    private final TicketService tickets;

    public AccountController(AppUserRepository u, CategoryRepository c, PasswordEncoder e, TicketService t) {
        users = u;
        categories = c;
        encoder = e;
        tickets = t;
    }

    private void create(String username, String password, AppUser.Role role) {
        if (!username.matches("[a-zA-Z0-9._-]{3,80}") || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || users.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Usuario inválido o existente; contraseña de 8 a 72 bytes.");
        users.save(new AppUser(username, encoder.encode(password), role));
    }

    @GetMapping("/register")
    String register() {
        return "register";
    }

    @PostMapping("/register")
    String register(@RequestParam String username, @RequestParam String password, RedirectAttributes flash) {
        try {
            create(username, password, AppUser.Role.VIEWER);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/admin/users")
    String users(Model m) {
        tickets.requireAdmin();
        m.addAttribute("accounts", users.findAll());
        return "users";
    }

    @PostMapping("/admin/users")
    String add(@RequestParam String username, @RequestParam String password, @RequestParam AppUser.Role role,
            RedirectAttributes flash) {
        tickets.requireAdmin();
        try {
            create(username, password, role);
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}")
    String edit(@PathVariable Long id, @RequestParam AppUser.Role role, @RequestParam boolean active) {
        tickets.requireAdmin();
        var u = users.findById(id).orElseThrow();
        if (u.getId().equals(tickets.current().getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes modificar tu propia cuenta");
        u.setRole(role);
        u.setActive(active);
        users.save(u);
        return "redirect:/admin/users";
    }

    @GetMapping("/profile")
    String profile(Model m) {
        m.addAttribute("account", tickets.current());
        return "profile";
    }

    @PostMapping("/profile")
    String password(@RequestParam String oldPassword, @RequestParam String password, RedirectAttributes flash) {
        var u = tickets.current();
        if (!encoder.matches(oldPassword, u.getPasswordHash()) || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            flash.addFlashAttribute("error", "Verifica la contraseña actual y la longitud de la nueva.");
        } else {
            u.setPasswordHash(encoder.encode(password));
            users.save(u);
            flash.addFlashAttribute("success", "Contraseña actualizada");
        }
        return "redirect:/profile";
    }

    @GetMapping("/admin/categories")
    String categories(Model m) {
        tickets.requireAdmin();
        m.addAttribute("categories", categories.findAllByOrderByNameAsc());
        return "categories";
    }

    @PostMapping("/admin/categories")
    String category(@RequestParam String name, RedirectAttributes flash) {
        tickets.requireAdmin();
        String clean = name.trim();
        if (clean.isEmpty() || clean.length() > 80
                || categories.findAll().stream().anyMatch(c -> c.getName().equalsIgnoreCase(clean))) {
            flash.addFlashAttribute("error", "Categoría inválida o duplicada");
        } else
            categories.save(new Category(clean));
        return "redirect:/admin/categories";
    }
}