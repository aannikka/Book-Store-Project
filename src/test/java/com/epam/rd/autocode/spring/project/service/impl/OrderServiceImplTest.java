package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.mapper.OrderMapper;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;
    private OrderDTO sampleOrderDTO;

    @BeforeEach
    void setUp() {
        sampleOrder = new Order();
        sampleOrderDTO = mock(OrderDTO.class);
    }

    @Test
    void getAllOrdersByClient_WhenOrdersExist_ShouldReturnMappedOrderList() {
        when(orderRepository.getAllOrdersByClient("client@example.com")).thenReturn(List.of(sampleOrder));
        when(orderMapper.toDTO(sampleOrder)).thenReturn(sampleOrderDTO);

        List<OrderDTO> result = orderService.getAllOrdersByClient("client@example.com");

        assertEquals(1, result.size());
        assertEquals(sampleOrderDTO, result.get(0));
        verify(orderRepository).getAllOrdersByClient("client@example.com");
        verify(orderMapper).toDTO(sampleOrder);
    }

    @Test
    void getAllOrdersByClient_WhenNoOrdersExist_ShouldReturnEmptyList() {
        when(orderRepository.getAllOrdersByClient("client@example.com")).thenReturn(List.of());

        List<OrderDTO> result = orderService.getAllOrdersByClient("client@example.com");

        assertTrue(result.isEmpty());
        verify(orderRepository).getAllOrdersByClient("client@example.com");
        verify(orderMapper, never()).toDTO(any());
    }

    @Test
    void getAllOrdersByEmployee_WhenOrdersExist_ShouldReturnMappedOrderList() {
        when(orderRepository.getAllOrdersByEmployee("employee@example.com")).thenReturn(List.of(sampleOrder));
        when(orderMapper.toDTO(sampleOrder)).thenReturn(sampleOrderDTO);

        List<OrderDTO> result = orderService.getAllOrdersByEmployee("employee@example.com");

        assertEquals(1, result.size());
        assertEquals(sampleOrderDTO, result.get(0));
        verify(orderRepository).getAllOrdersByEmployee("employee@example.com");
        verify(orderMapper).toDTO(sampleOrder);
    }

    @Test
    void getAllOrdersByEmployee_WhenNoOrdersExist_ShouldReturnEmptyList() {
        when(orderRepository.getAllOrdersByEmployee("employee@example.com")).thenReturn(List.of());

        List<OrderDTO> result = orderService.getAllOrdersByEmployee("employee@example.com");

        assertTrue(result.isEmpty());
        verify(orderRepository).getAllOrdersByEmployee("employee@example.com");
        verify(orderMapper, never()).toDTO(any());
    }

    @Test
    void addOrder_ShouldMapSaveAndReturnDTO() {
        Order savedOrder = new Order();
        OrderDTO savedOrderDTO = mock(OrderDTO.class);

        when(orderMapper.toEntity(sampleOrderDTO)).thenReturn(sampleOrder);
        when(orderRepository.save(sampleOrder)).thenReturn(savedOrder);
        when(orderMapper.toDTO(savedOrder)).thenReturn(savedOrderDTO);

        OrderDTO result = orderService.addOrder(sampleOrderDTO);

        assertEquals(savedOrderDTO, result);
        verify(orderMapper).toEntity(sampleOrderDTO);
        verify(orderRepository).save(sampleOrder);
        verify(orderMapper).toDTO(savedOrder);
    }
}