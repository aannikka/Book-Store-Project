package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.mapper.OrderMapper;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    @Override
    public List<OrderDTO> getAllOrdersByClient(String email) {
        return orderRepository.getAllOrdersByClient(email)
                .stream()
                .map(orderMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<OrderDTO> getAllOrdersByEmployee(String email) {
        return orderRepository.getAllOrdersByEmployee(email)
                .stream()
                .map(orderMapper::toDTO)
                .toList();
    }

    @Transactional
    @Override
    public OrderDTO addOrder(OrderDTO order) {
        return orderMapper.toDTO(orderRepository.save(orderMapper.toEntity(order)));
    }
}
