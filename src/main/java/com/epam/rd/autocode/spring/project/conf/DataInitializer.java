package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("prod")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (employeeRepository.getEmployeeByEmail("admin@bookstore.com").isEmpty()) {
            Employee admin = new Employee(
                    null,
                    "admin@bookstore.com",
                    passwordEncoder.encode("Admin123!"),
                    "Main Employee",
                    "+380501112233",
                    LocalDate.of(1995, 5, 15)
            );
            employeeRepository.save(admin);
        }

        if (clientRepository.getClientByEmail("client@bookstore.com").isEmpty()) {
            Client client = new Client(
                    null,
                    "client@bookstore.com",
                    passwordEncoder.encode("Client123!"),
                    "Test Customer",
                    new BigDecimal("1000.00")
            );
            clientRepository.save(client);
        }
    }
}