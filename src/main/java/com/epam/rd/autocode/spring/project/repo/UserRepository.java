package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    public Optional<User> findUserByEmail(String email) {
        return clientRepository.getClientByEmail(email)
                .<User>map(client -> client)
                .or(() -> employeeRepository.getEmployeeByEmail(email).map(employee -> employee));
    }
}