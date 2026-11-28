package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;

import java.util.*;

public interface OrderService {

    List<OrderDTO> getAllOrdersByClient(String clientEmail);

    List<OrderDTO> getAllOrdersByEmployee(String employeeEmail);

    OrderDTO addOrder(OrderDTO order);
}
