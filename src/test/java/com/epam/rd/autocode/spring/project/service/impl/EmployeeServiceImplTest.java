package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.EmployeeMapper;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee sampleEmployee;
    private EmployeeDTO sampleEmployeeDTO;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(1L);
        sampleEmployee.setEmail("employee@example.com");
        sampleEmployee.setPassword("encodedOldPass");
        sampleEmployee.setName("Alice Smith");
        sampleEmployee.setPhone("+380991234567");
        sampleEmployee.setBirthDate(LocalDate.of(1995, 5, 15));

        sampleEmployeeDTO = new EmployeeDTO();
        sampleEmployeeDTO.setEmail("employee@example.com");
        sampleEmployeeDTO.setPassword("RawPass123!");
        sampleEmployeeDTO.setName("Alice Smith");
        sampleEmployeeDTO.setPhone("+380991234567");
        sampleEmployeeDTO.setBirthDate(LocalDate.of(1995, 5, 15));
    }

    @Test
    void getAllEmployees_ShouldReturnMappedEmployeeList() {
        when(employeeRepository.findAll()).thenReturn(List.of(sampleEmployee));
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(sampleEmployeeDTO);

        List<EmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals(sampleEmployeeDTO, result.get(0));
        verify(employeeRepository).findAll();
        verify(employeeMapper).toDTO(sampleEmployee);
    }

    @Test
    void getEmployeeByEmail_WhenEmployeeExists_ShouldReturnEmployeeDTO() {
        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(sampleEmployeeDTO);

        EmployeeDTO result = employeeService.getEmployeeByEmail("employee@example.com");

        assertEquals(sampleEmployeeDTO, result);
        verify(employeeRepository).getEmployeeByEmail("employee@example.com");
    }

    @Test
    void getEmployeeByEmail_WhenEmployeeDoesNotExist_ShouldThrowNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeByEmail("missing@example.com"));
        verify(employeeMapper, never()).toDTO(any());
    }

    @Test
    void updateEmployeeByEmail_WhenAllFieldsProvided_ShouldUpdateFieldsAndEncodedPassword() {
        EmployeeDTO updateRequest = new EmployeeDTO();
        updateRequest.setEmail("employee@example.com");
        updateRequest.setName("Alice Johnson");
        updateRequest.setPhone("+380997654321");
        updateRequest.setBirthDate(LocalDate.of(1996, 8, 20));
        updateRequest.setPassword("NewStrongPass1!");

        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(passwordEncoder.encode("NewStrongPass1!")).thenReturn("encodedNewPass");
        when(employeeRepository.save(sampleEmployee)).thenReturn(sampleEmployee);
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(updateRequest);

        EmployeeDTO result = employeeService.updateEmployeeByEmail("employee@example.com", updateRequest);

        assertEquals(updateRequest, result);
        assertEquals("Alice Johnson", sampleEmployee.getName());
        assertEquals("+380997654321", sampleEmployee.getPhone());
        assertEquals(LocalDate.of(1996, 8, 20), sampleEmployee.getBirthDate());
        assertEquals("encodedNewPass", sampleEmployee.getPassword());

        verify(passwordEncoder).encode("NewStrongPass1!");
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    void updateEmployeeByEmail_WhenPasswordIsBlank_ShouldKeepExistingPassword() {
        EmployeeDTO updateRequest = new EmployeeDTO();
        updateRequest.setEmail("employee@example.com");
        updateRequest.setName("Alice Updated");
        updateRequest.setPhone("+380991112233");
        updateRequest.setBirthDate(LocalDate.of(1995, 5, 15));
        updateRequest.setPassword("   ");

        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(sampleEmployee)).thenReturn(sampleEmployee);
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(updateRequest);

        employeeService.updateEmployeeByEmail("employee@example.com", updateRequest);

        assertEquals("Alice Updated", sampleEmployee.getName());
        assertEquals("+380991112233", sampleEmployee.getPhone());
        assertEquals("encodedOldPass", sampleEmployee.getPassword());

        verify(passwordEncoder, never()).encode(any());
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    void updateEmployeeByEmail_WhenEmployeeDoesNotExist_ShouldThrowNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> employeeService.updateEmployeeByEmail("missing@example.com", sampleEmployeeDTO));

        verify(employeeRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateEmployeeByEmail_WhenPasswordIsNull_ShouldKeepExistingPassword() {
        EmployeeDTO updateRequest = new EmployeeDTO();
        updateRequest.setEmail("employee@example.com");
        updateRequest.setName("Alice NullPass");
        updateRequest.setPhone("+380991112233");
        updateRequest.setBirthDate(LocalDate.of(1995, 5, 15));
        updateRequest.setPassword(null);

        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(sampleEmployee)).thenReturn(sampleEmployee);
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(updateRequest);

        employeeService.updateEmployeeByEmail("employee@example.com", updateRequest);

        assertEquals("Alice NullPass", sampleEmployee.getName());
        assertEquals("encodedOldPass", sampleEmployee.getPassword());

        verify(passwordEncoder, never()).encode(any());
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    void deleteEmployeeByEmail_WhenEmployeeExists_ShouldUnlinkOrdersAndDeleteEmployee() {
        Order order1 = new Order();
        order1.setEmployee(sampleEmployee);
        Order order2 = new Order();
        order2.setEmployee(sampleEmployee);

        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));
        when(orderRepository.findAllByEmployee(sampleEmployee)).thenReturn(List.of(order1, order2));

        employeeService.deleteEmployeeByEmail("employee@example.com");

        assertNull(order1.getEmployee());
        assertNull(order2.getEmployee());

        InOrder inOrder = inOrder(orderRepository, employeeRepository);
        inOrder.verify(orderRepository).findAllByEmployee(sampleEmployee);
        inOrder.verify(employeeRepository).delete(sampleEmployee);
    }

    @Test
    void deleteEmployeeByEmail_WhenEmployeeDoesNotExist_ShouldThrowNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.deleteEmployeeByEmail("missing@example.com"));

        verify(orderRepository, never()).findAllByEmployee(any());
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void addEmployee_ShouldEncodePasswordSaveAndReturnDTO() {
        when(employeeMapper.toEntity(sampleEmployeeDTO)).thenReturn(sampleEmployee);
        when(passwordEncoder.encode("RawPass123!")).thenReturn("encodedRawPass");
        when(employeeRepository.save(sampleEmployee)).thenReturn(sampleEmployee);
        when(employeeMapper.toDTO(sampleEmployee)).thenReturn(sampleEmployeeDTO);

        EmployeeDTO result = employeeService.addEmployee(sampleEmployeeDTO);

        assertEquals(sampleEmployeeDTO, result);
        assertEquals("encodedRawPass", sampleEmployee.getPassword());
        verify(passwordEncoder).encode("RawPass123!");
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    void addEmployee_WhenEmployeeAlreadyExists_ShouldThrowAlreadyExistException() {
        when(employeeRepository.getEmployeeByEmail("employee@example.com")).thenReturn(Optional.of(sampleEmployee));

        assertThrows(AlreadyExistException.class, () -> employeeService.addEmployee(sampleEmployeeDTO));

        verify(employeeRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}