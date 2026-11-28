package com.epam.rd.autocode.spring.project.service.filters;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookFilter(
        String name,
        String genre,
        AgeGroup ageGroup,
        BigDecimal priceFrom,
        BigDecimal priceTo,
        LocalDate publicationDate,
        String author,
        Integer pagesFrom,
        Integer pagesTo,
        String characteristics,
        String description,
        Language language
) {}