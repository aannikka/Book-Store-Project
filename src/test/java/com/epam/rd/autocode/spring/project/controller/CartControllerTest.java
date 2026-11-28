package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.impl.CartService;
import com.epam.rd.autocode.spring.project.service.impl.OrderWorkflowService;
import jakarta.servlet.http.HttpServletRequest;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest extends BaseControllerTest {

    @MockBean
    private CartService cartService;

    @MockBean
    private OrderWorkflowService orderWorkflowService;

    private BookDTO sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new BookDTO(
                "Clean Code",
                "Programming",
                AgeGroup.ADULT,
                new BigDecimal("45.00"),
                LocalDate.of(2008, 8, 1),
                "Robert Martin",
                464,
                "Hardcover",
                "A Handbook of Agile Software Craftsmanship",
                Language.ENGLISH
        );
    }

    @Test
    void viewCart_ShouldReturnCartViewWithItemsAndTotalPrice() throws Exception {
        Map<BookDTO, Integer> items = Map.of(sampleBook, 2);
        BigDecimal total = new BigDecimal("90.00");

        when(cartService.getDetailedCart(any(HttpServletRequest.class))).thenReturn(items);
        when(cartService.calculateTotal(items)).thenReturn(total);

        mockMvc.perform(get("/cart"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart/view"))
                .andExpect(model().attribute("cartItems", items))
                .andExpect(model().attribute("totalPrice", total));

        verify(cartService).getDetailedCart(any(HttpServletRequest.class));
        verify(cartService).calculateTotal(items);
    }

    @Test
    void addToCart_ShouldAddBookAndRedirectToBooks() throws Exception {
        mockMvc.perform(post("/cart/add")
                        .param("bookName", "Clean Code"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/books"));

        verify(cartService).addBook(eq("Clean Code"), any(HttpServletRequest.class), any(HttpServletResponse.class));
    }

    @Test
    void updateQuantity_ShouldUpdateQuantityAndRedirectToCart() throws Exception {
        mockMvc.perform(post("/cart/update")
                        .param("bookName", "Clean Code")
                        .param("quantity", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        verify(cartService).updateQuantity(eq("Clean Code"), eq(3), any(HttpServletRequest.class), any(HttpServletResponse.class));
    }

    @Test
    void removeFromCart_ShouldRemoveBookAndRedirectToCart() throws Exception {
        mockMvc.perform(post("/cart/remove")
                        .param("bookName", "Clean Code"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        verify(cartService).removeBook(eq("Clean Code"), any(HttpServletRequest.class), any(HttpServletResponse.class));
    }

    @Test
    void checkout_ShouldProcessOrderClearCartAndRedirect() throws Exception {
        CustomPrincipal principal = mock(CustomPrincipal.class);
        when(principal.getEmail()).thenReturn("customer@example.com");

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );

        Map<String, Integer> quantities = Map.of("Clean Code", 2);
        when(cartService.getCartQuantities(any(HttpServletRequest.class))).thenReturn(quantities);

        mockMvc.perform(post("/cart/checkout")
                        .with(authentication(auth)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/orders/my"));

        verify(cartService).getCartQuantities(any(HttpServletRequest.class));
        verify(orderWorkflowService).checkout("customer@example.com", quantities);
        verify(cartService).clearCart(any(HttpServletResponse.class));
    }
}