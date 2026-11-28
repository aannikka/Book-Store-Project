package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderDTO {

    @NotBlank
    private String clientEmail;

    private String employeeEmail;

    @NotNull
    private LocalDateTime orderDate;

    @NotNull
    @PositiveOrZero
    private BigDecimal price;

    private List<BookItemDTO> bookItems;
}