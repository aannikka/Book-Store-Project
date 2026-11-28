package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderViewDTO;
import com.epam.rd.autocode.spring.project.exception.ApiException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.OrderMapper;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderWorkflowServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ClientBlockService clientBlockService;

    @InjectMocks
    private OrderWorkflowService orderWorkflowService;

    private Client sampleClient;
    private Employee sampleEmployee;
    private Book cleanCodeBook;
    private Book effectiveJavaBook;

    @BeforeEach
    void setUp() {
        sampleClient = new Client();
        sampleClient.setId(1L);
        sampleClient.setEmail("client@example.com");
        sampleClient.setName("John Doe");
        sampleClient.setBalance(new BigDecimal("200.00"));

        sampleEmployee = new Employee();
        sampleEmployee.setId(2L);
        sampleEmployee.setEmail("employee@example.com");
        sampleEmployee.setName("Alice Smith");

        cleanCodeBook = Book.builder()
                .id(10L)
                .name("Clean Code")
                .price(new BigDecimal("45.00"))
                .build();

        effectiveJavaBook = Book.builder()
                .id(11L)
                .name("Effective Java")
                .price(new BigDecimal("30.00"))
                .build();
    }

    @Test
    void checkout_WhenCartIsNull_ShouldThrowApiException() {
        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.checkout("client@example.com", null));

        assertEquals("Cart is empty", ex.getMessage());
        verifyNoInteractions(clientRepository, clientBlockService, bookRepository, orderRepository);
    }

    @Test
    void checkout_WhenCartIsEmpty_ShouldThrowApiException() {
        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.checkout("client@example.com", Map.of()));

        assertEquals("Cart is empty", ex.getMessage());
        verifyNoInteractions(clientRepository, clientBlockService, bookRepository, orderRepository);
    }

    @Test
    void checkout_WhenClientNotFound_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> orderWorkflowService.checkout("missing@example.com", Map.of("Clean Code", 1)));

        verifyNoInteractions(clientBlockService, bookRepository, orderRepository);
    }

    @Test
    void checkout_WhenClientIsBlocked_ShouldThrowApiException() {
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientBlockService.isBlocked("client@example.com")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.checkout("client@example.com", Map.of("Clean Code", 1)));

        assertEquals("Your account is blocked", ex.getMessage());
        verifyNoInteractions(bookRepository, orderRepository);
    }

    @Test
    void checkout_WhenBookNotFound_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientBlockService.isBlocked("client@example.com")).thenReturn(false);
        when(bookRepository.getBookByName("Unknown Book")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> orderWorkflowService.checkout("client@example.com", Map.of("Unknown Book", 1)));

        verify(clientRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_WhenClientBalanceIsNull_ShouldThrowApiException() {
        sampleClient.setBalance(null);
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientBlockService.isBlocked("client@example.com")).thenReturn(false);
        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(cleanCodeBook));

        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.checkout("client@example.com", Map.of("Clean Code", 1)));

        assertEquals("Insufficient balance to place order", ex.getMessage());
        verify(clientRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_WhenClientBalanceIsInsufficient_ShouldThrowApiException() {
        sampleClient.setBalance(new BigDecimal("89.99"));
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientBlockService.isBlocked("client@example.com")).thenReturn(false);
        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(cleanCodeBook));

        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.checkout("client@example.com", Map.of("Clean Code", 2)));

        assertEquals("Insufficient balance to place order", ex.getMessage());
        verify(clientRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkout_WhenValid_ShouldDeductBalanceCreateOrderAndReturnDTO() {
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put("Clean Code", 2);
        cart.put("Effective Java", 1);

        Order savedOrder = new Order();
        OrderDTO expectedDTO = mock(OrderDTO.class);

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientBlockService.isBlocked("client@example.com")).thenReturn(false);
        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(cleanCodeBook));
        when(bookRepository.getBookByName("Effective Java")).thenReturn(Optional.of(effectiveJavaBook));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(orderMapper.toDTO(savedOrder)).thenReturn(expectedDTO);

        OrderDTO result = orderWorkflowService.checkout("client@example.com", cart);

        assertEquals(expectedDTO, result);
        assertEquals(new BigDecimal("80.00"), sampleClient.getBalance());
        verify(clientRepository).save(sampleClient);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order capturedOrder = orderCaptor.getValue();
        assertEquals(sampleClient, capturedOrder.getClient());
        assertNull(capturedOrder.getEmployee());
        assertNotNull(capturedOrder.getOrderDate());
        assertEquals(new BigDecimal("120.00"), capturedOrder.getPrice());
        assertEquals(2, capturedOrder.getBookItems().size());
        assertEquals(cleanCodeBook, capturedOrder.getBookItems().get(0).getBook());
        assertEquals(2, capturedOrder.getBookItems().get(0).getQuantity());
        assertEquals(effectiveJavaBook, capturedOrder.getBookItems().get(1).getBook());
        assertEquals(1, capturedOrder.getBookItems().get(1).getQuantity());
    }

    @Test
    void getAllOrders_WhenOrdersExist_ShouldReturnMappedOrderViewDTOList() {
        LocalDateTime orderDate = LocalDateTime.of(2026, 11, 26, 12, 0);
        Order order = Order.builder()
                .id(100L)
                .client(sampleClient)
                .employee(sampleEmployee)
                .orderDate(orderDate)
                .price(new BigDecimal("90.00"))
                .build();

        OrderDTO dto = mock(OrderDTO.class);
        when(dto.getClientEmail()).thenReturn("client@example.com");
        when(dto.getEmployeeEmail()).thenReturn("employee@example.com");
        when(dto.getOrderDate()).thenReturn(orderDate);
        when(dto.getPrice()).thenReturn(new BigDecimal("90.00"));
        when(dto.getBookItems()).thenReturn(List.of());

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(orderMapper.toDTO(order)).thenReturn(dto);

        List<OrderViewDTO> result = orderWorkflowService.getAllOrders();

        OrderViewDTO expected = new OrderViewDTO(
                100L,
                "client@example.com",
                "employee@example.com",
                orderDate,
                new BigDecimal("90.00"),
                List.of()
        );
        assertEquals(1, result.size());
        org.assertj.core.api.Assertions.assertThat(result.get(0))
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void getAllOrders_WhenNoOrdersExist_ShouldReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(List.of());

        List<OrderViewDTO> result = orderWorkflowService.getAllOrders();

        assertTrue(result.isEmpty());
        verifyNoInteractions(orderMapper);
    }

    @Test
    void confirmOrder_WhenOrderNotFound_ShouldThrowNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> orderWorkflowService.confirmOrder(999L, "employee@example.com"));

        verifyNoInteractions(employeeRepository);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void confirmOrder_WhenOrderAlreadyConfirmed_ShouldThrowApiException() {
        Order confirmedOrder = Order.builder()
                .id(100L)
                .employee(sampleEmployee)
                .build();

        when(orderRepository.findById(100L)).thenReturn(Optional.of(confirmedOrder));

        ApiException ex = assertThrows(ApiException.class,
                () -> orderWorkflowService.confirmOrder(100L, "employee@example.com"));

        assertEquals("Order is already confirmed", ex.getMessage());
        verifyNoInteractions(employeeRepository);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void confirmOrder_WhenEmployeeNotFound_ShouldThrowNotFoundException() {
        Order pendingOrder = Order.builder()
                .id(100L)
                .employee(null)
                .build();

        when(orderRepository.findById(100L)).thenReturn(Optional.of(pendingOrder));
        when(employeeRepository.getEmployeeByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> orderWorkflowService.confirmOrder(100L, "missing@example.com"));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void confirmOrder_WhenValid_ShouldAssignEmployeeSaveAndReturnDTO() {
        Order pendingOrder = Order.builder()
                .id(100L)
                .employee(null)
                .build();
        OrderDTO expectedDTO = mock(OrderDTO.class);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(pendingOrder));
        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(orderRepository.save(pendingOrder)).thenReturn(pendingOrder);
        when(orderMapper.toDTO(pendingOrder)).thenReturn(expectedDTO);

        OrderDTO result = orderWorkflowService.confirmOrder(100L, "employee@example.com");

        assertEquals(expectedDTO, result);
        assertEquals(sampleEmployee, pendingOrder.getEmployee());
        verify(orderRepository).save(pendingOrder);
    }
}