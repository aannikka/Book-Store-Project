package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.mapper.EmployeeMapper;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final OrderRepository orderRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        return employeeRepository.getEmployeeByEmail(email)
                .map(employeeMapper::toDTO)
                .orElseThrow(()-> new NotFoundException("Employee with email " + email + " not found"));
    }

    @Transactional
    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employeeDTO) {
        Employee existingEmployee = employeeRepository.getEmployeeByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email " + email + " not found"));

        existingEmployee.setName(employeeDTO.getName());
        existingEmployee.setPhone(employeeDTO.getPhone());
        existingEmployee.setBirthDate(employeeDTO.getBirthDate());

        if (employeeDTO.getPassword() != null && !employeeDTO.getPassword().isBlank()) {
            existingEmployee.setPassword(passwordEncoder.encode(employeeDTO.getPassword()));
        }

        return employeeMapper.toDTO(employeeRepository.save(existingEmployee));
    }

    @Transactional
    @Override
    public void deleteEmployeeByEmail(String email) {
        Employee employee = employeeRepository.getEmployeeByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee with email " + email + " not found"));

        List<Order> confirmedOrders = orderRepository.findAllByEmployee(employee);
        confirmedOrders.forEach(order -> order.setEmployee(null));

        employeeRepository.delete(employee);
    }

    @Transactional
    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employeeDTO) {
        if (employeeRepository.getEmployeeByEmail(employeeDTO.getEmail()).isPresent()) {
            throw new AlreadyExistException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        Employee employee = employeeMapper.toEntity(employeeDTO);
        employee.setPassword(passwordEncoder.encode(employeeDTO.getPassword()));
        Employee savedEmployee = employeeRepository.save(employee);
        return employeeMapper.toDTO(savedEmployee);
    }
}
