package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.security.CustomPrincipal;
import com.epam.rd.autocode.spring.project.service.impl.CartService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/profile")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ProfileController {

    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final CartService cartService;

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal CustomPrincipal principal,
                              Authentication authentication,
                              Model model) {
        String email = principal.getEmail();
        if (hasRole(authentication, "ROLE_EMPLOYEE")) {
            model.addAttribute("user", employeeService.getEmployeeByEmail(email));
            model.addAttribute("isEmployee", true);
        } else {
            model.addAttribute("user", clientService.getClientByEmail(email));
            model.addAttribute("isEmployee", false);
        }
        return "profile/view";
    }

    @GetMapping("/edit")
    public String showEditForm(@AuthenticationPrincipal CustomPrincipal principal,
                               Authentication authentication,
                               Model model) {
        String email = principal.getEmail();
        if (hasRole(authentication, "ROLE_EMPLOYEE")) {
            EmployeeDTO employee = employeeService.getEmployeeByEmail(email);
            employee.setPassword("");
            model.addAttribute("user", employee);
            model.addAttribute("isEmployee", true);
        } else {
            ClientDTO client = clientService.getClientByEmail(email);
            client.setPassword("");
            model.addAttribute("user", client);
            model.addAttribute("isEmployee", false);
        }
        return "profile/edit";
    }

    @PostMapping("/edit")
    public String updateProfile(@AuthenticationPrincipal CustomPrincipal principal,
                                Authentication authentication,
                                @RequestParam String name,
                                @RequestParam(required = false) String password,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String birthDate) {
        if (password != null && !password.isBlank()
                && !password.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_*\\-]).{8,}$")) {
            return "redirect:/profile/edit?weakPassword";
        }

        String email = principal.getEmail();
        if (hasRole(authentication, "ROLE_EMPLOYEE")) {
            EmployeeDTO dto = employeeService.getEmployeeByEmail(email);
            dto.setName(name);
            dto.setPassword(password);
            if (phone != null) dto.setPhone(phone);
            if (birthDate != null && !birthDate.isBlank()) {
                dto.setBirthDate(java.time.LocalDate.parse(birthDate));
            }
            employeeService.updateEmployeeByEmail(email, dto);
        } else {
            ClientDTO dto = clientService.getClientByEmail(email);
            dto.setName(name);
            dto.setPassword(password);
            clientService.updateClientByEmail(email, dto);
        }
        return "redirect:/profile";
    }

    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public String deleteOwnAccount(@AuthenticationPrincipal CustomPrincipal principal,
                                   HttpServletResponse response) {
        clientService.deleteClientByEmail(principal.getEmail());
        cartService.clearCart(response);
        clearJwtCookie(response);
        return "redirect:/login?deleted";
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    private void clearJwtCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }
}