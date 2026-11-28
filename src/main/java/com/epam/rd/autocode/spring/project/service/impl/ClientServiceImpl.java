package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.ClientMapper;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final ClientMapper clientMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    @Override
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public ClientDTO getClientByEmail(String email) {
        return clientRepository.getClientByEmail(email)
                .map(clientMapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Client with email " + email + " not found"));
    }

    @Transactional
    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO clientDTO) {
        Client existingClient = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email " + email + " not found"));

        existingClient.setName(clientDTO.getName());
        if (clientDTO.getBalance() != null) {
            existingClient.setBalance(clientDTO.getBalance());
        }
        if (clientDTO.getPassword() != null && !clientDTO.getPassword().isBlank()) {
            existingClient.setPassword(passwordEncoder.encode(clientDTO.getPassword()));
        }

        return clientMapper.toDTO(clientRepository.save(existingClient));
    }

    @Transactional
    @Override
    public void deleteClientByEmail(String email) {
        Client client = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email " + email + " not found"));
        orderRepository.deleteAll(orderRepository.getAllOrdersByClient(email));
        clientRepository.delete(client);
    }

    @Transactional
    @Override
    public ClientDTO addClient(ClientDTO clientDTO) {
        if (clientRepository.getClientByEmail(clientDTO.getEmail()).isPresent()) {
            throw new AlreadyExistException("Client with email " + clientDTO.getEmail() + " already exists");
        }
        Client client = clientMapper.toEntity(clientDTO);
        client.setPassword(passwordEncoder.encode(clientDTO.getPassword()));
        Client savedClient = clientRepository.save(client);
        return clientMapper.toDTO(savedClient);
    }
}