package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.impl.CartService;
import com.epam.rd.autocode.spring.project.service.impl.OrderWorkflowService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/cart")
@PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final OrderWorkflowService orderWorkflowService;

    @GetMapping
    public String viewCart(HttpServletRequest request, Model model) {
        Map<BookDTO, Integer> items = cartService.getDetailedCart(request);
        model.addAttribute("cartItems", items);
        model.addAttribute("totalPrice", cartService.calculateTotal(items));
        return "cart/view";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam String bookName,
                            HttpServletRequest request,
                            HttpServletResponse response) {
        cartService.addBook(bookName, request, response);
        return "redirect:/api/v1/books";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam String bookName,
                                 @RequestParam int quantity,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        cartService.updateQuantity(bookName, quantity, request, response);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam String bookName,
                                 HttpServletRequest request,
                                 HttpServletResponse response) {
        cartService.removeBook(bookName, request, response);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal CustomPrincipal principal,
                           HttpServletRequest request,
                           HttpServletResponse response) {
        Map<String, Integer> quantities = cartService.getCartQuantities(request);
        orderWorkflowService.checkout(principal.getEmail(), quantities);
        cartService.clearCart(response);
        return "redirect:/api/v1/orders/my";
    }
}