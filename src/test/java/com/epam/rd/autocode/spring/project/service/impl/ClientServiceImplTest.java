package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.ClientMapper;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClientServiceImpl clientService;

    @Mock
    private OrderRepository orderRepository;

    private Client sampleClient;
    private ClientDTO sampleClientDTO;

    @BeforeEach
    void setUp() {
        sampleClient = new Client();
        sampleClient.setId(1L);
        sampleClient.setEmail("client@example.com");
        sampleClient.setPassword("encodedOldPass");
        sampleClient.setName("John Doe");
        sampleClient.setBalance(new BigDecimal("100.00"));

        sampleClientDTO = new ClientDTO();
        sampleClientDTO.setEmail("client@example.com");
        sampleClientDTO.setPassword("RawPass123!");
        sampleClientDTO.setName("John Doe");
        sampleClientDTO.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void getAllClients_ShouldReturnMappedClientList() {
        when(clientRepository.findAll()).thenReturn(List.of(sampleClient));
        when(clientMapper.toDTO(sampleClient)).thenReturn(sampleClientDTO);

        List<ClientDTO> result = clientService.getAllClients();

        assertEquals(1, result.size());
        assertEquals(sampleClientDTO, result.get(0));
        verify(clientRepository).findAll();
        verify(clientMapper).toDTO(sampleClient);
    }

    @Test
    void getClientByEmail_WhenClientExists_ShouldReturnClientDTO() {
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientMapper.toDTO(sampleClient)).thenReturn(sampleClientDTO);

        ClientDTO result = clientService.getClientByEmail("client@example.com");

        assertEquals(sampleClientDTO, result);
        verify(clientRepository).getClientByEmail("client@example.com");
    }

    @Test
    void getClientByEmail_WhenClientDoesNotExist_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.getClientByEmail("missing@example.com"));
        verify(clientMapper, never()).toDTO(any());
    }

    @Test
    void updateClientByEmail_WhenAllFieldsProvided_ShouldUpdateNameBalanceAndEncodedPassword() {
        ClientDTO updateRequest = new ClientDTO();
        updateRequest.setEmail("client@example.com");
        updateRequest.setName("Jane Doe");
        updateRequest.setBalance(new BigDecimal("250.50"));
        updateRequest.setPassword("NewStrongPass1!");

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(passwordEncoder.encode("NewStrongPass1!")).thenReturn("encodedNewPass");
        when(clientRepository.save(sampleClient)).thenReturn(sampleClient);
        when(clientMapper.toDTO(sampleClient)).thenReturn(updateRequest);

        ClientDTO result = clientService.updateClientByEmail("client@example.com", updateRequest);

        assertEquals(updateRequest, result);
        assertEquals("Jane Doe", sampleClient.getName());
        assertEquals(new BigDecimal("250.50"), sampleClient.getBalance());
        assertEquals("encodedNewPass", sampleClient.getPassword());

        verify(passwordEncoder).encode("NewStrongPass1!");
        verify(clientRepository).save(sampleClient);
    }

    @Test
    void updateClientByEmail_WhenPasswordIsBlankAndBalanceIsNull_ShouldKeepExistingPasswordAndBalance() {
        ClientDTO updateRequest = new ClientDTO();
        updateRequest.setEmail("client@example.com");
        updateRequest.setName("John Updated");
        updateRequest.setBalance(null);
        updateRequest.setPassword("   ");

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientRepository.save(sampleClient)).thenReturn(sampleClient);
        when(clientMapper.toDTO(sampleClient)).thenReturn(updateRequest);

        clientService.updateClientByEmail("client@example.com", updateRequest);

        assertEquals("John Updated", sampleClient.getName());
        assertEquals(new BigDecimal("100.00"), sampleClient.getBalance());
        assertEquals("encodedOldPass", sampleClient.getPassword());

        verify(passwordEncoder, never()).encode(any());
        verify(clientRepository).save(sampleClient);
    }

    @Test
    void updateClientByEmail_WhenClientDoesNotExist_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> clientService.updateClientByEmail("missing@example.com", sampleClientDTO));

        verify(clientRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateClientByEmail_WhenPasswordIsNull_ShouldKeepExistingPassword() {
        ClientDTO updateRequest = new ClientDTO();
        updateRequest.setEmail("client@example.com");
        updateRequest.setName("John NullPass");
        updateRequest.setBalance(new BigDecimal("120.00"));
        updateRequest.setPassword(null);

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(clientRepository.save(sampleClient)).thenReturn(sampleClient);
        when(clientMapper.toDTO(sampleClient)).thenReturn(updateRequest);

        clientService.updateClientByEmail("client@example.com", updateRequest);

        assertEquals("John NullPass", sampleClient.getName());
        assertEquals(new BigDecimal("120.00"), sampleClient.getBalance());
        assertEquals("encodedOldPass", sampleClient.getPassword());

        verify(passwordEncoder, never()).encode(any());
        verify(clientRepository).save(sampleClient);
    }

    @Test
    void deleteClientByEmail_WhenClientExists_ShouldDeleteOrdersAndClient() {
        List<Order> clientOrders = List.of(new Order());
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));
        when(orderRepository.getAllOrdersByClient("client@example.com")).thenReturn(clientOrders);

        clientService.deleteClientByEmail("client@example.com");

        InOrder inOrder = inOrder(orderRepository, clientRepository);
        inOrder.verify(orderRepository).deleteAll(clientOrders);
        inOrder.verify(clientRepository).delete(sampleClient);
    }

    @Test
    void deleteClientByEmail_WhenClientDoesNotExist_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.deleteClientByEmail("missing@example.com"));
        verify(orderRepository, never()).deleteAll(any());
        verify(clientRepository, never()).delete(any());
    }

    @Test
    void addClient_ShouldEncodePasswordSaveAndReturnDTO() {
        when(clientMapper.toEntity(sampleClientDTO)).thenReturn(sampleClient);
        when(passwordEncoder.encode("RawPass123!")).thenReturn("encodedRawPass");
        when(clientRepository.save(sampleClient)).thenReturn(sampleClient);
        when(clientMapper.toDTO(sampleClient)).thenReturn(sampleClientDTO);

        ClientDTO result = clientService.addClient(sampleClientDTO);

        assertEquals(sampleClientDTO, result);
        assertEquals("encodedRawPass", sampleClient.getPassword());
        verify(passwordEncoder).encode("RawPass123!");
        verify(clientRepository).save(sampleClient);
    }

    @Test
    void addClient_WhenClientAlreadyExists_ShouldThrowAlreadyExistException() {
        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(sampleClient));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(sampleClientDTO));

        verify(clientRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}