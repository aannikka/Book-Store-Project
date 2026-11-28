package com.epam.rd.autocode.spring.project.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Pattern(
        regexp = "^$|^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_*\\-]).{8,}$",
        message = "{validation.password.weak}"
)
public @interface ValidPassword {
    String message() default "{validation.password.weak}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}