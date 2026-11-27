package com.example.ticketapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;
import com.example.ticketapp.model.Ticket;
import com.example.ticketapp.repository.CategoryRepository;
import com.example.ticketapp.repository.TicketRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@org.springframework.security.test.context.support.WithMockUser(roles="ADMIN")
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldShowDashboardPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"));
    }

    @Test
    void shouldDownloadTicketsAsCsv() throws Exception {
        mockMvc.perform(get("/tickets/download"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=tickets.csv"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("ID,Titulo,Descripcion,Solicitante,Categoria,Prioridad,Estado")));
    }

    @Test
    void shouldSaveTicketWithCategoryInDatabase() throws Exception {
        long initialCount = ticketRepository.count();
        Long categoryId = categoryRepository.findAllByOrderByNameAsc().get(0).getId();

        mockMvc.perform(post("/tickets").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .param("title", "Pantalla sin señal")
                        .param("description", "El monitor del laboratorio no muestra imagen.")
                        .param("requester", "Luis")
                        .param("priority", "Alta")
                        .param("categoryId", categoryId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tickets"));

        assertEquals(initialCount + 1, ticketRepository.count());
        Ticket savedTicket = ticketRepository.findAllWithCategory().stream()
                .filter(ticket -> ticket.getTitle().equals("Pantalla sin señal"))
                .findFirst()
                .orElseThrow();
        assertEquals(categoryId, savedTicket.getCategory().getId());
    }

    @Test
    void shouldRejectInvalidTicketTitle() throws Exception {
        long initialCount = ticketRepository.count();
        Long categoryId = categoryRepository.findAllByOrderByNameAsc().get(0).getId();

        MvcResult result = mockMvc.perform(post("/tickets").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .param("title", "abc")
                        .param("description", "Descripción suficientemente larga")
                        .param("requester", "Luis")
                        .param("priority", "Media")
                        .param("categoryId", categoryId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("ticket-form"))
                .andExpect(model().attributeHasFieldErrors("ticketForm", "title"))
                .andReturn();

        assertTrue(result.getModelAndView().getModel().containsKey("categories"));
        assertEquals(initialCount, ticketRepository.count());
    }

    @Test
    void shouldShowTicketListWithCategories() throws Exception {
        mockMvc.perform(get("/tickets"))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hardware")));
    }

    @Test
    void shouldShowTenTicketsPerPageAndKeepSearchAcrossPages() throws Exception {
        MvcResult result = mockMvc.perform(get("/tickets").param("page", "2").param("q", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("tickets"))
                .andExpect(model().attribute("page", 2))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Página 2 de ")))
                .andReturn();

        int totalItems = (int) result.getModelAndView().getModel().get("totalItems");
        int totalPages = (int) result.getModelAndView().getModel().get("totalPages");
        assertEquals((totalItems + 9) / 10, totalPages);
        assertEquals(10, assertInstanceOf(java.util.List.class,
                result.getModelAndView().getModel().get("tickets")).size());
        mockMvc.perform(get("/tickets").param("page", "2").param("q", "e"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", 2))
                .andExpect(model().attribute("q", "e"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("q=e")));
    }

        @Test
        void shouldSearchTicketsIgnoringLetterCase() throws Exception {
                mockMvc.perform(get("/tickets").param("q", "IMPRESORA"))
                                .andExpect(status().isOk())
                                .andExpect(content().string(org.hamcrest.Matchers.containsString("No funciona la impresora")))
                                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Correo corporativo"))));
        }

        @Test
        void shouldShowMessageWhenSearchHasNoResults() throws Exception {
                mockMvc.perform(get("/tickets").param("q", "ticket-que-no-existe"))
                                .andExpect(status().isOk())
                                .andExpect(content().string(org.hamcrest.Matchers.containsString("No se encontraron tickets para esa búsqueda.")));
        }

    @Test
    void shouldUpdateExistingTicket() throws Exception {
        Ticket ticket = ticketRepository.findAllWithCategory().stream()
                .filter(existing -> existing.getTitle().equals("Correo corporativo"))
                .findFirst()
                .orElseThrow();
        Long categoryId = categoryRepository.findAllByOrderByNameAsc().get(0).getId();

        mockMvc.perform(post("/tickets").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                        .param("id", ticket.getId().toString())
                        .param("title", "Correo institucional")
                        .param("description", "Problemas para iniciar sesión en el correo institucional.")
                        .param("requester", "Carlos")
                        .param("priority", "Media")
                        .param("status", "En progreso")
                        .param("categoryId", categoryId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tickets"));

        assertEquals("Correo institucional", ticketRepository.findById(ticket.getId()).orElseThrow().getTitle());
    }

    @Test
    void shouldDeleteTicket() throws Exception {
        Ticket ticket = ticketRepository.findAllWithCategory().stream()
                .filter(existing -> existing.getTitle().equals("Solicitud de acceso"))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post("/tickets/delete/{id}", ticket.getId()).with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tickets"));

        assertTrue(ticketRepository.findById(ticket.getId()).isEmpty());
    }
}
