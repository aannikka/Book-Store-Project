package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private CartService cartService;

    private BookDTO cleanCodeBook;
    private BookDTO effectiveJavaBook;

    @BeforeEach
    void setUp() {
        cleanCodeBook = new BookDTO(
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

        effectiveJavaBook = new BookDTO(
                "Effective Java",
                "Programming",
                AgeGroup.ADULT,
                new BigDecimal("30.00"),
                LocalDate.of(2018, 1, 6),
                "Joshua Bloch",
                416,
                "Paperback",
                "Best practices for the Java platform",
                Language.ENGLISH
        );
    }

    @Test
    void getCartQuantities_WhenCookiesAreNull_ShouldReturnEmptyMap() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        Map<String, Integer> result = cartService.getCartQuantities(request);

        assertTrue(result.isEmpty());
    }

    @Test
    void getCartQuantities_WhenCartCookieIsMissingOrBlank_ShouldReturnEmptyMap() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("other", "value"), new Cookie("cart", "   "));

        Map<String, Integer> result = cartService.getCartQuantities(request);

        assertTrue(result.isEmpty());
    }

    @Test
    void getCartQuantities_WhenCartCookieHasValidAndInvalidEntries_ShouldDeserializeValidPositiveEntries() {
        String raw = URLEncoder.encode("Clean Code", StandardCharsets.UTF_8) + ":2|"
                + URLEncoder.encode("Effective Java", StandardCharsets.UTF_8) + ":0|"
                + "MalformedPair";
        String encoded = URLEncoder.encode(raw, StandardCharsets.UTF_8);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("cart", encoded));

        Map<String, Integer> result = cartService.getCartQuantities(request);

        assertEquals(1, result.size());
        assertEquals(2, result.get("Clean Code"));
        assertFalse(result.containsKey("Effective Java"));
    }

    @Test
    void addBook_WhenBookExistsAndNotInCart_ShouldAddWithQuantityOneAndSetCookie() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        cartService.addBook("Clean Code", request, response);

        Cookie savedCookie = response.getCookie("cart");
        assertNotNull(savedCookie);
        assertEquals("/", savedCookie.getPath());
        assertTrue(savedCookie.isHttpOnly());
        assertEquals(7 * 24 * 60 * 60, savedCookie.getMaxAge());

        MockHttpServletRequest nextRequest = new MockHttpServletRequest();
        nextRequest.setCookies(savedCookie);
        assertEquals(Map.of("Clean Code", 1), cartService.getCartQuantities(nextRequest));
    }

    @Test
    void addBook_WhenBookAlreadyInCart_ShouldIncrementQuantity() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);

        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        cartService.addBook("Clean Code", new MockHttpServletRequest(), firstResponse);

        MockHttpServletRequest secondRequest = new MockHttpServletRequest();
        secondRequest.setCookies(firstResponse.getCookie("cart"));
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();

        cartService.addBook("Clean Code", secondRequest, secondResponse);

        MockHttpServletRequest verifyRequest = new MockHttpServletRequest();
        verifyRequest.setCookies(secondResponse.getCookie("cart"));
        assertEquals(Map.of("Clean Code", 2), cartService.getCartQuantities(verifyRequest));
    }

    @Test
    void addBook_WhenBookDoesNotExist_ShouldThrowNotFoundExceptionAndNotSetCookie() {
        when(bookService.getBookByName("Unknown")).thenThrow(new NotFoundException("Not found"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(NotFoundException.class, () -> cartService.addBook("Unknown", request, response));
        assertNull(response.getCookie("cart"));
    }

    @Test
    void updateQuantity_WhenQuantityIsPositive_ShouldUpdateQuantityInCookie() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);
        MockHttpServletResponse addResponse = new MockHttpServletResponse();
        cartService.addBook("Clean Code", new MockHttpServletRequest(), addResponse);

        MockHttpServletRequest updateRequest = new MockHttpServletRequest();
        updateRequest.setCookies(addResponse.getCookie("cart"));
        MockHttpServletResponse updateResponse = new MockHttpServletResponse();

        cartService.updateQuantity("Clean Code", 5, updateRequest, updateResponse);

        MockHttpServletRequest verifyRequest = new MockHttpServletRequest();
        verifyRequest.setCookies(updateResponse.getCookie("cart"));
        assertEquals(Map.of("Clean Code", 5), cartService.getCartQuantities(verifyRequest));
    }

    @Test
    void updateQuantity_WhenQuantityIsZeroOrNegative_ShouldRemoveBookFromCart() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);
        MockHttpServletResponse addResponse = new MockHttpServletResponse();
        cartService.addBook("Clean Code", new MockHttpServletRequest(), addResponse);

        MockHttpServletRequest updateRequest = new MockHttpServletRequest();
        updateRequest.setCookies(addResponse.getCookie("cart"));
        MockHttpServletResponse updateResponse = new MockHttpServletResponse();

        cartService.updateQuantity("Clean Code", 0, updateRequest, updateResponse);

        Cookie updatedCookie = updateResponse.getCookie("cart");
        assertNotNull(updatedCookie);
        assertEquals("", updatedCookie.getValue());

        MockHttpServletRequest verifyRequest = new MockHttpServletRequest();
        verifyRequest.setCookies(updatedCookie);
        assertTrue(cartService.getCartQuantities(verifyRequest).isEmpty());
    }

    @Test
    void removeBook_ShouldRemoveOnlySpecifiedBookFromCart() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);
        when(bookService.getBookByName("Effective Java")).thenReturn(effectiveJavaBook);

        MockHttpServletResponse resp1 = new MockHttpServletResponse();
        cartService.addBook("Clean Code", new MockHttpServletRequest(), resp1);

        MockHttpServletRequest req2 = new MockHttpServletRequest();
        req2.setCookies(resp1.getCookie("cart"));
        MockHttpServletResponse resp2 = new MockHttpServletResponse();
        cartService.addBook("Effective Java", req2, resp2);

        MockHttpServletRequest removeReq = new MockHttpServletRequest();
        removeReq.setCookies(resp2.getCookie("cart"));
        MockHttpServletResponse removeResp = new MockHttpServletResponse();

        cartService.removeBook("Clean Code", removeReq, removeResp);

        MockHttpServletRequest verifyReq = new MockHttpServletRequest();
        verifyReq.setCookies(removeResp.getCookie("cart"));
        assertEquals(Map.of("Effective Java", 1), cartService.getCartQuantities(verifyReq));
    }

    @Test
    void clearCart_ShouldSetExpiredEmptyCookie() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        cartService.clearCart(response);

        Cookie clearedCookie = response.getCookie("cart");
        assertNotNull(clearedCookie);
        assertEquals("", clearedCookie.getValue());
        assertEquals("/", clearedCookie.getPath());
        assertEquals(0, clearedCookie.getMaxAge());
        assertTrue(clearedCookie.isHttpOnly());
    }

    @Test
    void getDetailedCart_ShouldMapBookNamesToBookDTOsWithQuantities() {
        when(bookService.getBookByName("Clean Code")).thenReturn(cleanCodeBook);
        when(bookService.getBookByName("Effective Java")).thenReturn(effectiveJavaBook);

        MockHttpServletResponse resp1 = new MockHttpServletResponse();
        cartService.addBook("Clean Code", new MockHttpServletRequest(), resp1);

        MockHttpServletRequest req2 = new MockHttpServletRequest();
        req2.setCookies(resp1.getCookie("cart"));
        MockHttpServletResponse resp2 = new MockHttpServletResponse();
        cartService.addBook("Effective Java", req2, resp2);

        MockHttpServletRequest req3 = new MockHttpServletRequest();
        req3.setCookies(resp2.getCookie("cart"));

        Map<BookDTO, Integer> detailedCart = cartService.getDetailedCart(req3);

        assertEquals(2, detailedCart.size());
        assertEquals(1, detailedCart.get(cleanCodeBook));
        assertEquals(1, detailedCart.get(effectiveJavaBook));
    }

    @Test
    void calculateTotal_WhenCartHasItems_ShouldReturnTotalSum() {
        Map<BookDTO, Integer> detailedCart = new LinkedHashMap<>();
        detailedCart.put(cleanCodeBook, 2);
        detailedCart.put(effectiveJavaBook, 1);

        BigDecimal total = cartService.calculateTotal(detailedCart);

        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    void calculateTotal_WhenCartIsEmpty_ShouldReturnZero() {
        BigDecimal total = cartService.calculateTotal(Map.of());

        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void deserialize_WhenValueIsNull_ShouldReturnEmptyMap() {
        Map<String, Integer> result = ReflectionTestUtils.invokeMethod(cartService, "deserialize", (String) null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}