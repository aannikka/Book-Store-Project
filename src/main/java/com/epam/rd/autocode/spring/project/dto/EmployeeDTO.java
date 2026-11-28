package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.validation.OnCreate;
import com.epam.rd.autocode.spring.project.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmployeeDTO {
    @NotBlank
    private String email;

    @NotBlank(groups = OnCreate.class)
    @ValidPassword()
    private String password;

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotNull
    @PastOrPresent
    private LocalDate birthDate;
}
