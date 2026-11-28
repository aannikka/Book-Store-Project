package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.impl.ClientBlockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest extends BaseControllerTest {

    @MockBean
    private ClientService clientService;

    @MockBean
    private ClientBlockService clientBlockService;

    private ClientDTO sampleClient;

    @BeforeEach
    void setUp() {
        sampleClient = new ClientDTO();
        sampleClient.setEmail("client@example.com");
        sampleClient.setPassword("StrongPass123!");
        sampleClient.setName("John Doe");
        sampleClient.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void getAllClients_ShouldReturnListViewWithClientsAndBlockedEmails() throws Exception {
        List<ClientDTO> clients = List.of(sampleClient);
        Set<String> blockedEmails = Set.of("blocked@example.com");

        when(clientService.getAllClients()).thenReturn(clients);
        when(clientBlockService.getBlockedEmails()).thenReturn(blockedEmails);

        mockMvc.perform(get("/api/v1/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/list"))
                .andExpect(model().attribute("clients", clients))
                .andExpect(model().attribute("blockedEmails", blockedEmails));

        verify(clientService).getAllClients();
        verify(clientBlockService).getBlockedEmails();
    }

    @Test
    void getClientByEmail_ShouldReturnDetailsView() throws Exception {
        when(clientService.getClientByEmail("client@example.com")).thenReturn(sampleClient);

        mockMvc.perform(get("/api/v1/clients/{email}", "client@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/details"))
                .andExpect(model().attribute("client", sampleClient));

        verify(clientService).getClientByEmail("client@example.com");
    }

    @Test
    void showAddClientForm_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(get("/api/v1/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/form"))
                .andExpect(model().attributeExists("client"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    void addClient_WhenValid_ShouldSaveAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/clients/add")
                        .param("email", "client@example.com")
                        .param("password", "StrongPass123!")
                        .param("name", "John Doe")
                        .param("balance", "100.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/clients"));

        verify(clientService).addClient(any(ClientDTO.class));
    }

    @Test
    void addClient_WhenInvalid_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(post("/api/v1/clients/add")
                        .param("email", "invalid-email")
                        .param("password", "")
                        .param("name", "")
                        .param("balance", "-50.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/form"))
                .andExpect(model().attribute("isNew", true))
                .andExpect(model().attributeHasErrors("client"));

        verify(clientService, never()).addClient(any());
    }

    @Test
    void showEditClientForm_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        when(clientService.getClientByEmail("client@example.com")).thenReturn(sampleClient);

        mockMvc.perform(get("/api/v1/clients/edit/{email}", "client@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/form"))
                .andExpect(model().attribute("client", sampleClient))
                .andExpect(model().attribute("isNew", false));

        verify(clientService).getClientByEmail("client@example.com");
    }

    @Test
    void updateClient_WhenValid_ShouldUpdateAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/clients/edit/{email}", "client@example.com")
                        .param("email", "client@example.com")
                        .param("name", "Jane Doe")
                        .param("balance", "250.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/clients"));

        verify(clientService).updateClientByEmail(eq("client@example.com"), any(ClientDTO.class));
    }

    @Test
    void updateClient_WhenInvalid_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        mockMvc.perform(post("/api/v1/clients/edit/{email}", "client@example.com")
                        .param("email", "invalid-email")
                        .param("name", "")
                        .param("balance", "-10.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/form"))
                .andExpect(model().attribute("isNew", false))
                .andExpect(model().attributeHasErrors("client"));

        verify(clientService, never()).updateClientByEmail(any(), any());
    }

    @Test
    void deleteClient_ShouldDeleteAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/clients/delete/{email}", "client@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/clients"));

        verify(clientService).deleteClientByEmail("client@example.com");
    }

    @Test
    void blockClient_ShouldBlockAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/clients/block/{email}", "client@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/clients"));

        verify(clientBlockService).blockClient("client@example.com");
    }

    @Test
    void unblockClient_ShouldUnblockAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/clients/unblock/{email}", "client@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/clients"));

        verify(clientBlockService).unblockClient("client@example.com");
    }
}