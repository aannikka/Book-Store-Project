package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.validation.OnCreate;
import com.epam.rd.autocode.spring.project.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ClientDTO {
    @NotBlank
    @Email
    private String email;

    @NotBlank(groups = OnCreate.class)
    @ValidPassword()
    private String password;

    @NotBlank
    private String name;

    @NotNull
    @PositiveOrZero
    private BigDecimal balance;
}