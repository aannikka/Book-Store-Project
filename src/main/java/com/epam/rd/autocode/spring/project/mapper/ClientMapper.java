package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.model.Client;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientMapper {
    private final ModelMapper modelMapper;

    public ClientDTO toDTO(Client client) {
        return modelMapper.map(client, ClientDTO.class);
    }

    public Client  toEntity(ClientDTO clientDTO) {
        Client client = modelMapper.map(clientDTO, Client.class);
        client.setId(null);
        return client;
    }
}