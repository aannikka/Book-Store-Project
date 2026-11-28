package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.impl.OrderWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderWorkflowService orderWorkflowService;

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public String getMyOrders(@AuthenticationPrincipal CustomPrincipal principal, Model model) {
        model.addAttribute("orders", orderService.getAllOrdersByClient(principal.getEmail()));
        model.addAttribute("showId", false);
        return "orders/list";
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public String getAllOrders(Model model) {
        model.addAttribute("orders", orderWorkflowService.getAllOrders());
        model.addAttribute("showId", true);
        return "orders/list";
    }

    @GetMapping("/my-confirmed")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public String getEmployeeConfirmedOrders(@AuthenticationPrincipal CustomPrincipal principal, Model model) {
        model.addAttribute("orders", orderService.getAllOrdersByEmployee(principal.getEmail()));
        return "orders/list";
    }

    @PostMapping("/confirm/{id}")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public String confirmOrder(@PathVariable Long id,
                               @AuthenticationPrincipal CustomPrincipal principal) {
        orderWorkflowService.confirmOrder(id, principal.getEmail());
        return "redirect:/api/v1/orders";
    }
}