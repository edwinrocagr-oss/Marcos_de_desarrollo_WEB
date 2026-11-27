package com.example.ticketapp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
@SpringBootTest @AutoConfigureMockMvc
class SecurityTest {
 @Autowired com.example.ticketapp.repository.AppUserRepository accounts;
 @Autowired org.springframework.security.crypto.password.PasswordEncoder passwords;
 @Test void persistedAccounts(){var admin=accounts.findByUsername("admin").orElseThrow();var viewer=accounts.findByUsername("consulta").orElseThrow();org.junit.jupiter.api.Assertions.assertEquals(com.example.ticketapp.model.AppUser.Role.ADMIN,admin.getRole());org.junit.jupiter.api.Assertions.assertEquals(com.example.ticketapp.model.AppUser.Role.VIEWER,viewer.getRole());org.junit.jupiter.api.Assertions.assertTrue(passwords.matches("AdminDemo2026!",admin.getPasswordHash()));}
 @Test void databaseLogin() throws Exception {mvc.perform(post("/login").param("username","admin").param("password","AdminDemo2026!").with(csrf())).andExpect(redirectedUrl("/"));mvc.perform(post("/login").param("username","consulta").param("password","Consulta2026!").with(csrf())).andExpect(redirectedUrl("/"));}
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 @Test void anonymous() throws Exception {mvc.perform(get("/tickets")).andExpect(status().is3xxRedirection());mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());}
 @Test void viewer() throws Exception {mvc.perform(get("/tickets").with(user("consulta").roles("VIEWER"))).andExpect(status().isOk());mvc.perform(post("/tickets/delete/1").with(user("consulta").roles("VIEWER")).with(csrf())).andExpect(status().isForbidden());}
 @Test void csrfRequired() throws Exception {mvc.perform(post("/tickets/delete/1").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());}
 @Test void jwt() throws Exception {String body=mvc.perform(post("/api/auth/login").contentType("application/json").content("{\"username\":\"consulta\",\"password\":\"Consulta2026!\"}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();String token=json.readTree(body).get("token").asText();mvc.perform(get("/api/tickets").header("Authorization","Bearer "+token)).andExpect(status().isOk());mvc.perform(delete("/api/tickets/1").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());}
}
