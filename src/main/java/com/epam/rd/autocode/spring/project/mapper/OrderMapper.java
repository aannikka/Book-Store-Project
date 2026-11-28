package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final BookItemMapper bookItemMapper;

    public OrderDTO toDTO(Order order) {
        String clientEmail = order.getClient() != null ? order.getClient().getEmail() : null;
        String employeeEmail = order.getEmployee() != null ? order.getEmployee().getEmail() : null;

        List<BookItemDTO> bookItems = order.getBookItems() != null
                ? order.getBookItems().stream().map(bookItemMapper::toDTO).toList()
                : Collections.emptyList();

        return new OrderDTO(
                clientEmail,
                employeeEmail,
                order.getOrderDate(),
                order.getPrice(),
                bookItems
        );
    }

    public Order toEntity(OrderDTO orderDTO) {
        Order order = new Order();
        order.setOrderDate(orderDTO.getOrderDate());
        order.setPrice(orderDTO.getPrice());

        if (orderDTO.getClientEmail() != null) {
            Client client = new Client();
            client.setEmail(orderDTO.getClientEmail());
            order.setClient(client);
        }

        if (orderDTO.getEmployeeEmail() != null) {
            Employee employee = new Employee();
            employee.setEmail(orderDTO.getEmployeeEmail());
            order.setEmployee(employee);
        }

        if (orderDTO.getBookItems() != null) {
            order.setBookItems(
                    orderDTO.getBookItems().stream()
                            .map(bookItemMapper::toEntity)
                            .toList()
            );
        }

        return order;
    }
}