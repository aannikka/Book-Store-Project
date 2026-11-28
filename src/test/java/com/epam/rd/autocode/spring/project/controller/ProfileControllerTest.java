package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.impl.CartService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
class ProfileControllerTest extends BaseControllerTest {

    @MockBean
    private ClientService clientService;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private CartService cartService;

    private EmployeeDTO sampleEmployee;
    private ClientDTO sampleClient;

    @BeforeEach
    void setUp() {
        sampleEmployee = new EmployeeDTO();
        sampleEmployee.setEmail("employee@example.com");
        sampleEmployee.setPassword("encodedPass");
        sampleEmployee.setName("Alice Smith");
        sampleEmployee.setPhone("+380991234567");
        sampleEmployee.setBirthDate(LocalDate.of(1995, 5, 15));

        sampleClient = new ClientDTO();
        sampleClient.setEmail("client@example.com");
        sampleClient.setPassword("encodedPass");
        sampleClient.setName("John Doe");
        sampleClient.setBalance(new BigDecimal("150.00"));
    }

    private UsernamePasswordAuthenticationToken authWithRole(String email, String role) {
        CustomPrincipal principal = mock(CustomPrincipal.class);
        when(principal.getEmail()).thenReturn(email);
        return new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    @Test
    void viewProfile_WhenEmployee_ShouldReturnViewWithEmployeeAndIsEmployeeTrue() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(get("/profile")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view"))
                .andExpect(model().attribute("user", sampleEmployee))
                .andExpect(model().attribute("isEmployee", true));

        verify(employeeService).getEmployeeByEmail("employee@example.com");
        verifyNoInteractions(clientService);
    }

    @Test
    void viewProfile_WhenCustomer_ShouldReturnViewWithClientAndIsEmployeeFalse() throws Exception {
        var auth = authWithRole("client@example.com", "ROLE_CUSTOMER");
        when(clientService.getClientByEmail("client@example.com")).thenReturn(sampleClient);

        mockMvc.perform(get("/profile")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view"))
                .andExpect(model().attribute("user", sampleClient))
                .andExpect(model().attribute("isEmployee", false));

        verify(clientService).getClientByEmail("client@example.com");
        verifyNoInteractions(employeeService);
    }

    @Test
    void showEditForm_WhenEmployee_ShouldMaskPasswordAndReturnEditView() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(get("/profile/edit")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/edit"))
                .andExpect(model().attribute("user", sampleEmployee))
                .andExpect(model().attribute("isEmployee", true));

        assertEquals("", sampleEmployee.getPassword());
        verify(employeeService).getEmployeeByEmail("employee@example.com");
    }

    @Test
    void showEditForm_WhenCustomer_ShouldMaskPasswordAndReturnEditView() throws Exception {
        var auth = authWithRole("client@example.com", "ROLE_CUSTOMER");
        when(clientService.getClientByEmail("client@example.com")).thenReturn(sampleClient);

        mockMvc.perform(get("/profile/edit")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/edit"))
                .andExpect(model().attribute("user", sampleClient))
                .andExpect(model().attribute("isEmployee", false));

        assertEquals("", sampleClient.getPassword());
        verify(clientService).getClientByEmail("client@example.com");
    }

    @Test
    void updateProfile_WhenWeakPassword_ShouldRedirectWithWeakPasswordError() throws Exception {
        var auth = authWithRole("client@example.com", "ROLE_CUSTOMER");

        mockMvc.perform(post("/profile/edit")
                        .with(authentication(auth))
                        .param("name", "John Doe")
                        .param("password", "weak"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile/edit?weakPassword"));

        verifyNoInteractions(clientService, employeeService);
    }

    @Test
    void updateProfile_WhenEmployeeAndValid_ShouldUpdateEmployeeAndRedirect() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(post("/profile/edit")
                        .with(authentication(auth))
                        .param("name", "Alice Updated")
                        .param("password", "StrongPass1!")
                        .param("phone", "+380997654321")
                        .param("birthDate", "1996-06-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        assertEquals("Alice Updated", sampleEmployee.getName());
        assertEquals("StrongPass1!", sampleEmployee.getPassword());
        assertEquals("+380997654321", sampleEmployee.getPhone());
        assertEquals(LocalDate.of(1996, 6, 20), sampleEmployee.getBirthDate());
        verify(employeeService).updateEmployeeByEmail("employee@example.com", sampleEmployee);
    }

    @Test
    void updateProfile_WhenCustomerAndValid_ShouldUpdateClientAndRedirect() throws Exception {
        var auth = authWithRole("client@example.com", "ROLE_CUSTOMER");
        when(clientService.getClientByEmail("client@example.com")).thenReturn(sampleClient);

        mockMvc.perform(post("/profile/edit")
                        .with(authentication(auth))
                        .param("name", "John Updated")
                        .param("password", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        assertEquals("John Updated", sampleClient.getName());
        assertEquals("", sampleClient.getPassword());
        verify(clientService).updateClientByEmail("client@example.com", sampleClient);
    }

    @Test
    void updateProfile_WhenEmployeeAndOptionalParamsAreNull_ShouldKeepExistingFields() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(post("/profile/edit")
                        .with(authentication(auth))
                        .param("name", "Alice Minimal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        assertEquals("Alice Minimal", sampleEmployee.getName());
        assertNull(sampleEmployee.getPassword());
        assertEquals("+380991234567", sampleEmployee.getPhone());
        assertEquals(LocalDate.of(1995, 5, 15), sampleEmployee.getBirthDate());
        verify(employeeService).updateEmployeeByEmail("employee@example.com", sampleEmployee);
    }

    @Test
    void updateProfile_WhenEmployeeAndBirthDateIsBlank_ShouldKeepExistingBirthDate() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(post("/profile/edit")
                        .with(authentication(auth))
                        .param("name", "Alice Blank Date")
                        .param("birthDate", "   "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        assertEquals(LocalDate.of(1995, 5, 15), sampleEmployee.getBirthDate());
        verify(employeeService).updateEmployeeByEmail("employee@example.com", sampleEmployee);
    }

    @Test
    void deleteOwnAccount_ShouldDeleteClientClearCartAndJwtCookieAndRedirect() throws Exception {
        var auth = authWithRole("client@example.com", "ROLE_CUSTOMER");

        mockMvc.perform(post("/profile/delete")
                        .with(authentication(auth)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?deleted"))
                .andExpect(cookie().value("jwt", ""))
                .andExpect(cookie().path("jwt", "/"))
                .andExpect(cookie().maxAge("jwt", 0))
                .andExpect(cookie().httpOnly("jwt", true));

        verify(clientService).deleteClientByEmail("client@example.com");
        verify(cartService).clearCart(any(HttpServletResponse.class));
    }
}