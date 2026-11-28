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
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderWorkflowService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final OrderMapper orderMapper;
    private final ClientBlockService clientBlockService;

    @Transactional
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public OrderDTO checkout(String clientEmail, Map<String, Integer> cartQuantities) {
        if (cartQuantities == null || cartQuantities.isEmpty()) {
            throw new ApiException("Cart is empty", "CODE_EMPTY_CART");
        }

        Client client = clientRepository.getClientByEmail(clientEmail)
                .orElseThrow(() -> new NotFoundException("Client not found: " + clientEmail));

        if (clientBlockService.isBlocked(clientEmail)) {
            throw new ApiException("Your account is blocked", "CODE_ACCOUNT_BLOCKED");
        }

        Order order = Order.builder()
                .client(client)
                .employee(null)
                .orderDate(LocalDateTime.now())
                .price(BigDecimal.ZERO)
                .bookItems(new ArrayList<>())
                .build();

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entry : cartQuantities.entrySet()) {
            Book book = bookRepository.getBookByName(entry.getKey())
                    .orElseThrow(() -> new NotFoundException("Book not found: " + entry.getKey()));
            int qty = entry.getValue();

            BookItem item = BookItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(qty)
                    .build();

            order.getBookItems().add(item);
            totalPrice = totalPrice.add(book.getPrice().multiply(BigDecimal.valueOf(qty)));
        }

        BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(totalPrice) < 0) {
            throw new ApiException("Insufficient balance to place order", "CODE_INSUFFICIENT_FUNDS");
        }

        client.setBalance(balance.subtract(totalPrice));
        clientRepository.save(client);

        order.setPrice(totalPrice);
        Order savedOrder = orderRepository.save(order);
        return orderMapper.toDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public List<OrderViewDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> {
                    OrderDTO dto = orderMapper.toDTO(order);
                    return new OrderViewDTO(
                            order.getId(),
                            dto.getClientEmail(),
                            dto.getEmployeeEmail(),
                            dto.getOrderDate(),
                            dto.getPrice(),
                            dto.getBookItems()
                    );
                })
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public OrderDTO confirmOrder(Long orderId, String employeeEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found with id: " + orderId));

        if (order.getEmployee() != null) {
            throw new ApiException("Order is already confirmed", "CODE_ORDER_ALREADY_CONFIRMED");
        }

        Employee employee = employeeRepository.getEmployeeByEmail(employeeEmail)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeEmail));

        order.setEmployee(employee);
        return orderMapper.toDTO(orderRepository.save(order));
    }
}