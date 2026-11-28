package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BlockedClient;
import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientBlockService {

    private final BlockedClientRepository blockedClientRepository;
    private final ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public boolean isBlocked(String email) {
        return blockedClientRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public Set<String> getBlockedEmails() {
        return blockedClientRepository.findAll().stream()
                .map(BlockedClient::getEmail)
                .collect(Collectors.toSet());
    }

    @Transactional
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public void blockClient(String email) {
        clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email " + email + " not found"));
        if (!blockedClientRepository.existsByEmail(email)) {
            blockedClientRepository.save(new BlockedClient(email));
        }
    }

    @Transactional
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
    public void unblockClient(String email) {
        blockedClientRepository.deleteByEmail(email);
    }
}