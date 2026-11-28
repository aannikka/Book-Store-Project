package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.validation.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public String getAllEmployees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employees/list";
    }

    @GetMapping("/{email}")
    public String getEmployeeByEmail(@PathVariable String email, Model model) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);
        model.addAttribute("employee", employee);
        return "employees/details";
    }

    @GetMapping("/add")
    public String showAddEmployeeForm(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        model.addAttribute("isNew", true);
        return "employees/form";
    }

    @PostMapping("/add")
    public String addEmployee(@Validated({Default.class, OnCreate.class}) @ModelAttribute("employee") EmployeeDTO employeeDTO,
                              BindingResult bindingResult,
                              Model model) {
        if(bindingResult.hasErrors()){
            model.addAttribute("isNew", true);
            return "employees/form";
        }
        employeeService.addEmployee(employeeDTO);
        return "redirect:/api/v1/employees";
    }

    @GetMapping("/edit/{email}")
    public String showEditEmployeeForm(@PathVariable String email, Model model) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);
        model.addAttribute("employee", employee);
        model.addAttribute("isNew", false);
        return "employees/form";
    }

    @PostMapping("/edit/{email}")
    public String updateEmployee(@PathVariable String email,
                                 @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                                 BindingResult bindingResult,
                                 Model model) {
        if(bindingResult.hasErrors()){
            model.addAttribute("isNew", false);
            return "employees/form";
        }
        employeeService.updateEmployeeByEmail(email, employeeDTO);
        return "redirect:/api/v1/employees";
    }

    @PostMapping("/delete/{email}")
    public String deleteEmployee(@PathVariable String email) {
        employeeService.deleteEmployeeByEmail(email);
        return "redirect:/api/v1/employees";
    }
}
