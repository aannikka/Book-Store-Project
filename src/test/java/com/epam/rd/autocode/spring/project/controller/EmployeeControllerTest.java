package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest extends BaseControllerTest {

    @MockBean
    private EmployeeService employeeService;

    private EmployeeDTO sampleEmployee;

    @BeforeEach
    void setUp() {
        sampleEmployee = new EmployeeDTO();
        sampleEmployee.setEmail("employee@example.com");
        sampleEmployee.setPassword("StrongPass123!");
        sampleEmployee.setName("Alice Smith");
        sampleEmployee.setPhone("+380991234567");
        sampleEmployee.setBirthDate(LocalDate.of(1995, 5, 15));
    }

    @Test
    void getAllEmployees_ShouldReturnListViewWithEmployees() throws Exception {
        List<EmployeeDTO> employees = List.of(sampleEmployee);
        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/list"))
                .andExpect(model().attribute("employees", employees));

        verify(employeeService).getAllEmployees();
    }

    @Test
    void getEmployeeByEmail_ShouldReturnDetailsView() throws Exception {
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(get("/api/v1/employees/{email}", "employee@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/details"))
                .andExpect(model().attribute("employee", sampleEmployee));

        verify(employeeService).getEmployeeByEmail("employee@example.com");
    }

    @Test
    void showAddEmployeeForm_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(get("/api/v1/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/form"))
                .andExpect(model().attributeExists("employee"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    void addEmployee_WhenValid_ShouldSaveAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/employees/add")
                        .param("email", "employee@example.com")
                        .param("password", "StrongPass123!")
                        .param("name", "Alice Smith")
                        .param("phone", "+380991234567")
                        .param("birthDate", "1995-05-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/employees"));

        verify(employeeService).addEmployee(any(EmployeeDTO.class));
    }

    @Test
    void addEmployee_WhenInvalid_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(post("/api/v1/employees/add")
                        .param("email", "invalid-email")
                        .param("password", "")
                        .param("name", "")
                        .param("phone", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/form"))
                .andExpect(model().attribute("isNew", true))
                .andExpect(model().attributeHasErrors("employee"));

        verify(employeeService, never()).addEmployee(any());
    }

    @Test
    void showEditEmployeeForm_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        when(employeeService.getEmployeeByEmail("employee@example.com")).thenReturn(sampleEmployee);

        mockMvc.perform(get("/api/v1/employees/edit/{email}", "employee@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/form"))
                .andExpect(model().attribute("employee", sampleEmployee))
                .andExpect(model().attribute("isNew", false));

        verify(employeeService).getEmployeeByEmail("employee@example.com");
    }

    @Test
    void updateEmployee_WhenValid_ShouldUpdateAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/employees/edit/{email}", "employee@example.com")
                        .param("email", "employee@example.com")
                        .param("name", "Alice Johnson")
                        .param("phone", "+380997654321")
                        .param("birthDate", "1995-05-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/employees"));

        verify(employeeService).updateEmployeeByEmail(eq("employee@example.com"), any(EmployeeDTO.class));
    }

    @Test
    void updateEmployee_WhenInvalid_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        mockMvc.perform(post("/api/v1/employees/edit/{email}", "employee@example.com")
                        .param("email", "invalid-email")
                        .param("name", "")
                        .param("phone", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employees/form"))
                .andExpect(model().attribute("isNew", false))
                .andExpect(model().attributeHasErrors("employee"));

        verify(employeeService, never()).updateEmployeeByEmail(any(), any());
    }

    @Test
    void deleteEmployee_ShouldDeleteAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/employees/delete/{email}", "employee@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/employees"));

        verify(employeeService).deleteEmployeeByEmail("employee@example.com");
    }
}