package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final String CART_COOKIE_NAME = "cart";
    private final BookService bookService;

    public Map<String, Integer> getCartQuantities(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return new LinkedHashMap<>();
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> CART_COOKIE_NAME.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .map(this::deserialize)
                .orElseGet(LinkedHashMap::new);
    }

    public void addBook(String bookName, HttpServletRequest request, HttpServletResponse response) {
        bookService.getBookByName(bookName);
        Map<String, Integer> cart = getCartQuantities(request);
        cart.merge(bookName, 1, Integer::sum);
        saveCartCookie(cart, response);
    }

    public void updateQuantity(String bookName, int quantity, HttpServletRequest request, HttpServletResponse response) {
        Map<String, Integer> cart = getCartQuantities(request);
        if (quantity <= 0) {
            cart.remove(bookName);
        } else {
            cart.put(bookName, quantity);
        }
        saveCartCookie(cart, response);
    }

    public void removeBook(String bookName, HttpServletRequest request, HttpServletResponse response) {
        Map<String, Integer> cart = getCartQuantities(request);
        cart.remove(bookName);
        saveCartCookie(cart, response);
    }

    public void clearCart(HttpServletResponse response) {
        Cookie cookie = new Cookie(CART_COOKIE_NAME, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    public Map<BookDTO, Integer> getDetailedCart(HttpServletRequest request) {
        Map<String, Integer> raw = getCartQuantities(request);
        Map<BookDTO, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : raw.entrySet()) {
            result.put(bookService.getBookByName(entry.getKey()), entry.getValue());
        }
        return result;
    }

    public BigDecimal calculateTotal(Map<BookDTO, Integer> detailedCart) {
        return detailedCart.entrySet().stream()
                .map(e -> e.getKey().getPrice().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void saveCartCookie(Map<String, Integer> cart, HttpServletResponse response) {
        String encoded = serialize(cart);
        Cookie cookie = new Cookie(CART_COOKIE_NAME, encoded);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);
    }

    private String serialize(Map<String, Integer> cart) {
        if (cart.isEmpty()) return "";
        String raw = cart.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + ":" + e.getValue())
                .collect(Collectors.joining("|"));
        return URLEncoder.encode(raw, StandardCharsets.UTF_8);
    }

    private Map<String, Integer> deserialize(String value) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (value == null || value.isBlank()) return map;
        String decoded = URLDecoder.decode(value, StandardCharsets.UTF_8);
        for (String pair : decoded.split("\\|")) {
            String[] parts = pair.split(":");
            if (parts.length == 2) {
                String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                int qty = Integer.parseInt(parts[1]);
                if (qty > 0) map.put(name, qty);
            }
        }
        return map;
    }
}