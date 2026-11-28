package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AuthException;
import com.epam.rd.autocode.spring.project.security.SecurityService;
import com.epam.rd.autocode.spring.project.security.TokenDetails;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.validation.OnCreate;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final ClientService clientService;
    private final SecurityService securityService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        ClientDTO clientDTO = new ClientDTO();
        clientDTO.setBalance(java.math.BigDecimal.ZERO);
        model.addAttribute("client", clientDTO);
        return "register";
    }

    @PostMapping("/register")
    public String registerClient(@Validated({Default.class, OnCreate.class}) @ModelAttribute("client") ClientDTO clientDTO,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        clientService.addClient(clientDTO);
        return "redirect:/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletResponse response) {

        TokenDetails tokenDetails = securityService.authenticate(email, password)
                .orElseThrow(() -> new AuthException("Bad credentials", "INVALID_LOGIN"));

        Cookie cookie = new Cookie("jwt", tokenDetails.getToken());
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(3600);
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);

        return "redirect:/profile";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie jwtCookie = new Cookie("jwt", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);

        response.addCookie(jwtCookie);
        SecurityContextHolder.clearContext();
        return "redirect:/api/v1/books";
    }
}