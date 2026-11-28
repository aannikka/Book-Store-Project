package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AuthException;
import com.epam.rd.autocode.spring.project.security.SecurityService;
import com.epam.rd.autocode.spring.project.security.TokenDetails;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest extends BaseControllerTest {

    @MockBean
    private ClientService clientService;

    @MockBean
    private SecurityService securityService;

    @Test
    void loginPage_ShouldReturnLoginView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void registerPage_ShouldReturnRegisterViewWithZeroBalanceClient() throws Exception {
        MvcResult result = mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("client"))
                .andReturn();

        ClientDTO client = (ClientDTO) result.getModelAndView().getModel().get("client");
        assertEquals(BigDecimal.ZERO, client.getBalance());
    }

    @Test
    void registerClient_WhenValid_ShouldAddClientAndRedirectToLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .param("email", "client@example.com")
                        .param("password", "StrongPass123!")
                        .param("name", "John Doe")
                        .param("balance", "0.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(clientService).addClient(any(ClientDTO.class));
    }

    @Test
    void registerClient_WhenInvalid_ShouldReturnRegisterView() throws Exception {
        mockMvc.perform(post("/register")
                        .param("email", "invalid-email")
                        .param("password", "")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasErrors("client"));

        verify(clientService, never()).addClient(any());
    }

    @Test
    void login_WhenCredentialsValid_ShouldSetJwtCookieAndRedirectToProfile() throws Exception {
        TokenDetails tokenDetails = mock(TokenDetails.class);
        when(tokenDetails.getToken()).thenReturn("mock-jwt-token");
        when(securityService.authenticate("client@example.com", "StrongPass123!"))
                .thenReturn(Optional.of(tokenDetails));

        mockMvc.perform(post("/login")
                        .param("email", "client@example.com")
                        .param("password", "StrongPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"))
                .andExpect(cookie().value("jwt", "mock-jwt-token"))
                .andExpect(cookie().httpOnly("jwt", true))
                .andExpect(cookie().path("jwt", "/"))
                .andExpect(cookie().maxAge("jwt", 3600))
                .andExpect(cookie().attribute("jwt", "SameSite", "Lax"));

        verify(securityService).authenticate("client@example.com", "StrongPass123!");
    }

    @Test
    void login_WhenCredentialsInvalid_ShouldThrowAuthException() throws Exception {
        when(securityService.authenticate("wrong@example.com", "wrongpass"))
                .thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/login")
                        .param("email", "wrong@example.com")
                        .param("password", "wrongpass"))
                .andReturn();

        assertInstanceOf(AuthException.class, result.getResolvedException());
        verify(securityService).authenticate("wrong@example.com", "wrongpass");
    }

    @Test
    void logout_ShouldClearJwtCookieAndRedirectToBooks() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/books"))
                .andExpect(cookie().maxAge("jwt", 0))
                .andExpect(cookie().path("jwt", "/"))
                .andExpect(cookie().httpOnly("jwt", true));
    }
}