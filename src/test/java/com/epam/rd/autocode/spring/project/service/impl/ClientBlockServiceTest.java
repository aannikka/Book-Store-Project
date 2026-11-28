package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BlockedClient;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientBlockServiceTest {

    @Mock
    private BlockedClientRepository blockedClientRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientBlockService clientBlockService;

    @Test
    void isBlocked_WhenClientIsBlocked_ShouldReturnTrue() {
        when(blockedClientRepository.existsByEmail("blocked@example.com")).thenReturn(true);

        boolean result = clientBlockService.isBlocked("blocked@example.com");

        assertTrue(result);
        verify(blockedClientRepository).existsByEmail("blocked@example.com");
    }

    @Test
    void isBlocked_WhenClientIsNotBlocked_ShouldReturnFalse() {
        when(blockedClientRepository.existsByEmail("active@example.com")).thenReturn(false);

        boolean result = clientBlockService.isBlocked("active@example.com");

        assertFalse(result);
        verify(blockedClientRepository).existsByEmail("active@example.com");
    }

    @Test
    void getBlockedEmails_WhenBlockedClientsExist_ShouldReturnSetOfEmails() {
        List<BlockedClient> blockedClients = List.of(
                new BlockedClient("first@example.com"),
                new BlockedClient("second@example.com")
        );
        when(blockedClientRepository.findAll()).thenReturn(blockedClients);

        Set<String> result = clientBlockService.getBlockedEmails();

        assertEquals(Set.of("first@example.com", "second@example.com"), result);
        verify(blockedClientRepository).findAll();
    }

    @Test
    void getBlockedEmails_WhenNoBlockedClientsExist_ShouldReturnEmptySet() {
        when(blockedClientRepository.findAll()).thenReturn(List.of());

        Set<String> result = clientBlockService.getBlockedEmails();

        assertTrue(result.isEmpty());
        verify(blockedClientRepository).findAll();
    }

    @Test
    void blockClient_WhenClientExistsAndNotBlockedYet_ShouldSaveBlockedClient() {
        Client client = new Client();
        client.setEmail("client@example.com");

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(client));
        when(blockedClientRepository.existsByEmail("client@example.com")).thenReturn(false);

        clientBlockService.blockClient("client@example.com");

        ArgumentCaptor<BlockedClient> captor = ArgumentCaptor.forClass(BlockedClient.class);
        verify(blockedClientRepository).save(captor.capture());
        assertEquals("client@example.com", captor.getValue().getEmail());
    }

    @Test
    void blockClient_WhenClientExistsAndAlreadyBlocked_ShouldNotSaveDuplicate() {
        Client client = new Client();
        client.setEmail("client@example.com");

        when(clientRepository.getClientByEmail("client@example.com")).thenReturn(Optional.of(client));
        when(blockedClientRepository.existsByEmail("client@example.com")).thenReturn(true);

        clientBlockService.blockClient("client@example.com");

        verify(blockedClientRepository, never()).save(any());
    }

    @Test
    void blockClient_WhenClientDoesNotExist_ShouldThrowNotFoundException() {
        when(clientRepository.getClientByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientBlockService.blockClient("missing@example.com"));

        verify(blockedClientRepository, never()).existsByEmail(any());
        verify(blockedClientRepository, never()).save(any());
    }

    @Test
    void unblockClient_ShouldDeleteByEmail() {
        clientBlockService.unblockClient("client@example.com");

        verify(blockedClientRepository).deleteByEmail("client@example.com");
    }
}