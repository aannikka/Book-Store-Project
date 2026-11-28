package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.impl.OrderWorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest extends BaseControllerTest {

    @MockBean
    private OrderService orderService;

    @MockBean
    private OrderWorkflowService orderWorkflowService;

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
    void getMyOrders_ShouldReturnListViewWithOrdersAndShowIdFalse() throws Exception {
        var auth = authWithRole("customer@example.com", "ROLE_CUSTOMER");
        when(orderService.getAllOrdersByClient("customer@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/orders/my")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/list"))
                .andExpect(model().attribute("orders", List.of()))
                .andExpect(model().attribute("showId", false));

        verify(orderService).getAllOrdersByClient("customer@example.com");
    }

    @Test
    void getAllOrders_ShouldReturnListViewWithOrdersAndShowIdTrue() throws Exception {
        when(orderWorkflowService.getAllOrders()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/list"))
                .andExpect(model().attribute("orders", List.of()))
                .andExpect(model().attribute("showId", true));

        verify(orderWorkflowService).getAllOrders();
    }

    @Test
    void getEmployeeConfirmedOrders_ShouldReturnListViewWithOrders() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");
        when(orderService.getAllOrdersByEmployee("employee@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/orders/my-confirmed")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/list"))
                .andExpect(model().attribute("orders", List.of()));

        verify(orderService).getAllOrdersByEmployee("employee@example.com");
    }

    @Test
    void confirmOrder_ShouldConfirmOrderAndRedirect() throws Exception {
        var auth = authWithRole("employee@example.com", "ROLE_EMPLOYEE");

        mockMvc.perform(post("/api/v1/orders/confirm/{id}", 1L)
                        .with(authentication(auth)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/orders"));

        verify(orderWorkflowService).confirmOrder(1L, "employee@example.com");
    }
}